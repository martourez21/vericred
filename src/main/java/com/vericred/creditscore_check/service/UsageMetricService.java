package com.vericred.creditscore_check.service;


import com.vericred.creditscore_check.dto.CreditScoreResult;
import com.vericred.creditscore_check.dto.EndpointUsage;
import com.vericred.creditscore_check.dto.UsageStatsResponse;
import com.vericred.creditscore_check.dto.UsageSummary;
import com.vericred.creditscore_check.events.ApiCallEvent;
import com.vericred.creditscore_check.events.QuotaExceededEvent;
import com.vericred.creditscore_check.model.UsageMetric;
import com.vericred.creditscore_check.repository.UsageMetricRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class UsageMetricService {

    private final UsageMetricRepository usageMetricRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ApplicationEventPublisher eventPublisher;
    private final SubscriptionService subscriptionService;

    @Async
    public void recordApiCall(String clientId, String endpoint, String method,
                              int statusCode, long responseTimeMs) {

        UsageMetric metric = UsageMetric.builder()
                .clientId(clientId)
                .endpoint(endpoint)
                .method(method)
                .statusCode(statusCode)
                .responseTimeMs(responseTimeMs)
                .timestamp(LocalDateTime.now())
                .build();

        usageMetricRepository.save(metric);

        // Update real-time metrics in Redis
        updateRealTimeMetrics(clientId, endpoint, statusCode);

        // Increment subscription usage
        subscriptionService.incrementUsage(clientId, 1);

        // Publish API call event for monitoring
        publishApiCallEvent(clientId, endpoint, method, statusCode, responseTimeMs);
    }

    public void recordCreditScoreCalculation(String clientId, CreditScoreResult result) {
        // Record specific metrics for credit scoring operations
        String endpoint = "/api/v1/credit-scoring/calculate";
        recordApiCall(clientId, endpoint, "POST", 200, System.currentTimeMillis());

        // Update credit scoring specific metrics
        updateCreditScoringMetrics(clientId, result);
    }

    public UsageSummary getUsageSummary(String clientId, LocalDate from, LocalDate to) {
        List<UsageMetric> metrics = usageMetricRepository
                .findByClientIdAndTimestampBetween(clientId, from.atStartOfDay(), to.atTime(23, 59, 59));

        int totalRequests = metrics.size();
        int successfulRequests = (int) metrics.stream()
                .filter(m -> m.getStatusCode() < 400)
                .count();

        double averageResponseTime = metrics.stream()
                .mapToLong(UsageMetric::getResponseTimeMs)
                .average()
                .orElse(0.0);

        List<EndpointUsage> topEndpoints = getTopEndpoints(metrics);
        Map<String, Integer> dailyUsage = getDailyUsageBreakdown(metrics);
        double errorRate = totalRequests > 0 ?
                (double) (totalRequests - successfulRequests) / totalRequests * 100 : 0.0;

        return UsageSummary.builder()
                .totalRequests(totalRequests)
                .successfulRequests(successfulRequests)
                .averageResponseTime(averageResponseTime)
                .topEndpoints(topEndpoints)
                .dailyUsage(dailyUsage)
                .errorRate(errorRate)
                .build();
    }

    public UsageStatsResponse getUsageStats(String clientId) {
        var subscription = subscriptionService.getActiveSubscription(clientId);

        return UsageStatsResponse.builder()
                .usedQuota(subscription.getUsedQuota())
                .totalQuota(subscription.getMonthlyQuota())
                .remainingQuota(subscription.getMonthlyQuota() - subscription.getUsedQuota())
                .quotaResetDate(subscription.getExpiresAt().toString())
                .currentRateLimit(subscription.getRateLimitPerHour())
                .build();
    }

    private void updateRealTimeMetrics(String clientId, String endpoint, int statusCode) {
        String key = "metrics:" + clientId + ":" + LocalDate.now();
        redisTemplate.opsForHash().increment(key, "total_requests", 1);

        if (statusCode < 400) {
            redisTemplate.opsForHash().increment(key, "successful_requests", 1);
        } else {
            redisTemplate.opsForHash().increment(key, "failed_requests", 1);
        }

        redisTemplate.expire(key, Duration.ofDays(30));
    }

    private void updateCreditScoringMetrics(String clientId, CreditScoreResult result) {
        String key = "credit_metrics:" + clientId + ":" + LocalDate.now();
        redisTemplate.opsForHash().increment(key, "credit_calculations", 1);
        redisTemplate.opsForHash().increment(key, "score_" + result.getCategory(), 1);
        redisTemplate.expire(key, Duration.ofDays(30));
    }

    private List<EndpointUsage> getTopEndpoints(List<UsageMetric> metrics) {
        return metrics.stream()
                .collect(Collectors.groupingBy(
                        UsageMetric::getEndpoint,
                        Collectors.averagingLong(UsageMetric::getResponseTimeMs)
                ))
                .entrySet().stream()
                .map(entry -> EndpointUsage.builder()
                        .endpoint(entry.getKey())
                        .count((int) metrics.stream().filter(m -> m.getEndpoint().equals(entry.getKey())).count())
                        .avgResponseTime(entry.getValue())
                        .build())
                .sorted((a, b) -> Integer.compare(b.getCount(), a.getCount()))
                .limit(10)
                .collect(Collectors.toList());
    }

    private Map<String, Integer> getDailyUsageBreakdown(List<UsageMetric> metrics) {
        return metrics.stream()
                .collect(Collectors.groupingBy(
                        m -> m.getTimestamp().toLocalDate().toString(),
                        Collectors.collectingAndThen(Collectors.counting(), Math::toIntExact)
                ));
    }

    private void publishApiCallEvent(String clientId, String endpoint, String method,
                                     int statusCode, long responseTime) {
        ApiCallEvent event = ApiCallEvent.builder()
                .clientId(clientId)
                .endpoint(endpoint)
                .method(method)
                .statusCode(statusCode)
                .responseTime(responseTime)
                .timestamp(LocalDateTime.now())
                .build();

        eventPublisher.publishEvent(event);
    }

    @EventListener
    public void handleQuotaExceeded(QuotaExceededEvent event) {
        log.warn("Quota exceeded for client: {}", event.getClientId());

        // Update subscription status if needed
        if (event.isHardLimit()) {
            // Could suspend subscription or send alerts
            log.error("Hard quota limit exceeded for client: {}", event.getClientId());
        }
    }
}