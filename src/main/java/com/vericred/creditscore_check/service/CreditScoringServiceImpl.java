package com.vericred.creditscore_check.service;

import com.vericred.creditscore_check.dto.*;
import com.vericred.creditscore_check.events.QuotaExceededEvent;
import com.vericred.creditscore_check.exception.*;
import com.vericred.creditscore_check.model.*;
import com.vericred.creditscore_check.repository.*;
import com.vericred.creditscore_check.service.usecase.CreditScoringService;
import com.vericred.creditscore_check.service.usecase.RateLimitService;
import com.vericred.creditscore_check.utils.CreditScoreCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreditScoringServiceImpl implements CreditScoringService {

    private static final String CREDIT_SCORE_CACHE = "credit-scores";
    private static final String SUBSCRIPTION_NOT_FOUND = "Active subscription not found for client: %s";
    private static final String RATE_LIMIT_EXCEEDED = "Rate limit of %d/hour exceeded for client: %s";
    private static final String QUOTA_EXCEEDED = "Monthly quota of %d exceeded for client: %s";
    private static final int DEFAULT_RETRY_ATTEMPTS = 3;
    private static final long CACHE_TTL_HOURS = 24;
    private static final double QUOTA_WARNING_THRESHOLD = 0.9; // 90% of quota

    private final CreditScoreCalculator creditScoreCalculator;
    private final SubscriptionRepository subscriptionRepository;
    private final RateLimitService rateLimitService;
    private final UsageMetricService usageMetricService;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    @Cacheable(value = CREDIT_SCORE_CACHE, key = "#request.userId + ':' + #request.hashCode()",
            unless = "#result == null")
    @Retryable(maxAttempts = DEFAULT_RETRY_ATTEMPTS, exclude = {
            ResourceNotFoundException.class,
            RateLimitExceededException.class,
            OptimisticLockingFailureException.class
    })
    public CreditScoreResponse calculateCreditScore(CreditScoreRequest request, String clientId) {
        log.info("Calculating credit score for user: {} from client: {}", request.getUserId(), clientId);

        long startTime = System.currentTimeMillis();

        try {
            Subscription subscription = validateAndGetSubscription(clientId);
            checkQuotaWarningThreshold(subscription);

            CreditScoreResponse response = creditScoreCalculator.calculate(request);

            recordUsageMetrics(clientId, request, response, subscription, startTime);

            return response;
        } catch (Exception e) {
            log.error("Error calculating credit score for user: {} from client: {}",
                    request.getUserId(), clientId, e);
            throw e;
        }
    }

    private Subscription validateAndGetSubscription(String clientId) {
        return subscriptionRepository.findByClientId(clientId)
                .filter(sub -> sub.getStatus() == SubscriptionStatus.ACTIVE)
                .filter(sub -> sub.getExpiresAt() == null || sub.getExpiresAt().isAfter(LocalDateTime.now()))
                .map(subscription -> {
                    validateRateLimits(clientId, subscription);
                    validateQuota(subscription);
                    return subscription;
                })
                .orElseThrow(() -> {
                    log.warn("No active subscription found for client: {}", clientId);
                    return new ResourceNotFoundException(String.format(SUBSCRIPTION_NOT_FOUND, clientId));
                });
    }

    private void checkQuotaWarningThreshold(Subscription subscription) {
        if (subscription.getUsedQuota() >= subscription.getMonthlyQuota() * QUOTA_WARNING_THRESHOLD) {
            log.warn("Client {} is approaching monthly quota limit: {}/{}",
                    subscription.getClientId(),
                    subscription.getUsedQuota(),
                    subscription.getMonthlyQuota());
            // Could publish a warning event here if needed
        }
    }

    private void validateRateLimits(String clientId, Subscription subscription) {
        if (!rateLimitService.isAllowed(clientId, subscription.getRateLimitPerHour())) {
            log.warn("Rate limit exceeded for client: {} (Limit: {}/hour)",
                    clientId, subscription.getRateLimitPerHour());
            throw new RateLimitExceededException(
                    String.format(RATE_LIMIT_EXCEEDED, subscription.getRateLimitPerHour(), clientId));
        }
    }

    private void validateQuota(Subscription subscription) {
        if (subscription.getUsedQuota() >= subscription.getMonthlyQuota()) {
            log.warn("Monthly quota exceeded for client: {} (Limit: {}/month)",
                    subscription.getClientId(), subscription.getMonthlyQuota());
            publishQuotaExceededEvent(subscription.getClientId(), true);
            throw new QuotaExceededException(
                    String.format(QUOTA_EXCEEDED, subscription.getMonthlyQuota(), subscription.getClientId()));
        }
    }

    private void recordUsageMetrics(String clientId, CreditScoreRequest request,
                                    CreditScoreResponse response, Subscription subscription,
                                    long startTime) {
        try {
            // Update subscription usage
            subscription.incrementUsedQuota();
            subscription.setUpdatedAt(LocalDateTime.now());
            subscriptionRepository.save(subscription);

            // Record metrics
            long processingTime = System.currentTimeMillis() - startTime;
            usageMetricService.recordCreditScoreCalculation(clientId, toCreditScoreResult(response));
            usageMetricService.recordApiCall(clientId, "/api/v1/credit-scoring/calculate",
                    "POST", 200, processingTime);

            log.debug("Usage metrics updated for client: {}", clientId);
        } catch (OptimisticLockingFailureException e) {
            log.error("Concurrent modification detected for subscription: {}", subscription.getId(), e);
            throw e;
        } catch (Exception e) {
            log.error("Failed to update usage metrics for client: {}", clientId, e);
            throw new MetricRecordingException("Failed to record usage metrics");
        }
    }

    private CreditScoreResult toCreditScoreResult(CreditScoreResponse response) {
        return CreditScoreResult.builder()
                .score(response.getCreditScore())
                .category(response.getScoreCategory())
                .factors(response.getFactors())
                .build();
    }

    private void publishQuotaExceededEvent(String clientId, boolean isHardLimit) {
        eventPublisher.publishEvent(new QuotaExceededEvent(clientId, isHardLimit));
    }

    @CacheEvict(value = CREDIT_SCORE_CACHE, allEntries = true)
    public void clearCreditScoreCache() {
        log.info("Clearing credit score cache");
    }

    public UsageStatsResponse getUsageStats(String clientId) {
        return usageMetricService.getUsageStats(clientId);
    }
}