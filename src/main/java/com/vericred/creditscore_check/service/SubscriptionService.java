package com.vericred.creditscore_check.service;

import com.vericred.creditscore_check.dto.CreateSubscriptionRequest;
import com.vericred.creditscore_check.dto.SubscriptionRequest;
import com.vericred.creditscore_check.dto.SubscriptionUpdateRequest;
import com.vericred.creditscore_check.exception.InvalidSubscriptionOperationException;
import com.vericred.creditscore_check.exception.SubscriptionNotFoundException;
import com.vericred.creditscore_check.model.Subscription;
import com.vericred.creditscore_check.model.SubscriptionStatus;
import com.vericred.creditscore_check.model.SubscriptionTier;
import com.vericred.creditscore_check.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final NotificationService notificationService;
    private final PaymentService paymentService;

    public Subscription createSubscription(SubscriptionRequest request) {
        validateSubscriptionRequest(request);

        SubscriptionTierConfig config = getTierConfig(request.getTier());

        Subscription subscription = Subscription.builder()
                .clientId(request.getClientId())
                .tier(request.getTier())
                .rateLimitPerHour(config.getRateLimit())
                .monthlyQuota(config.getMonthlyQuota())
                .startsAt(LocalDateTime.now())
                .expiresAt(calculateExpirationDate(request.getTier()))
                .status(SubscriptionStatus.ACTIVE)
                .autoRenew(request.getAutoRenew())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        subscription = subscriptionRepository.save(subscription);

        // Send welcome notification
        notificationService.sendWelcomeNotification(subscription);

        return subscription;
    }

    public List<Subscription> getAllSubscriptions() {
        return subscriptionRepository.findAll();
    }


    public Subscription getActiveSubscription(String clientId) {
        return subscriptionRepository.findByClientIdAndStatus(clientId, SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new SubscriptionNotFoundException(clientId));
    }

    public void upgradeSubscription(String clientId, SubscriptionTier newTier) {
        Subscription subscription = getActiveSubscription(clientId);

        if (subscription.getTier().ordinal() >= newTier.ordinal()) {
            throw new InvalidSubscriptionOperationException("Cannot downgrade subscription");
        }

        // Prorate billing
        BigDecimal prorationAmount = calculateProration(subscription, newTier);
        paymentService.chargeProration(clientId, prorationAmount);

        // Update subscription
        SubscriptionTierConfig newConfig = getTierConfig(newTier);
        subscription.setTier(newTier);
        subscription.setRateLimitPerHour(newConfig.getRateLimit());
        subscription.setMonthlyQuota(newConfig.getMonthlyQuota());
        subscription.setUpdatedAt(LocalDateTime.now());

        subscriptionRepository.save(subscription);

        notificationService.sendUpgradeNotification(subscription);
    }

    public void incrementUsage(String clientId, int amount) {
        subscriptionRepository.incrementUsedQuota(clientId, amount);
    }

    @Scheduled(cron = "0 0 2 * * ?") // Daily at 2 AM
    public void checkExpiringSubscriptions() {
        LocalDateTime warningDate = LocalDateTime.now().plusDays(7);
        List<Subscription> expiring = subscriptionRepository
                .findByExpiresAtBetweenAndStatus(LocalDateTime.now(), warningDate, SubscriptionStatus.ACTIVE);

        expiring.forEach(subscription -> {
            notificationService.sendExpirationWarning(subscription);

            // Auto-renew if configured
            if (Boolean.TRUE.equals(subscription.getAutoRenew())) {
                try {
                    renewSubscription(subscription.getClientId());
                } catch (Exception e) {
                    log.warn("Auto-renewal failed for client: {}", subscription.getClientId(), e);
                    notificationService.sendPaymentFailedNotification(subscription);
                }
            }
        });
    }

    @Scheduled(cron = "0 0 0 1 * ?") // Monthly on 1st day at midnight
    public void resetMonthlyQuotas() {
        List<Subscription> activeSubscriptions = subscriptionRepository.findActiveSubscriptionsByTier(null);
        activeSubscriptions.forEach(subscription -> {
            subscriptionRepository.resetQuota(subscription.getId());
            log.info("Reset monthly quota for client: {}", subscription.getClientId());
        });
    }

    private void validateSubscriptionRequest(SubscriptionRequest request) {

        if (request.getClientId() == null || request.getClientId().trim().isEmpty()) {
            throw new IllegalArgumentException("Client ID cannot be empty");
        }
    }

    private SubscriptionTierConfig getTierConfig(SubscriptionTier tier) {
        return switch (tier) {
            case FREE -> SubscriptionTierConfig.builder()
                    .rateLimit(10).monthlyQuota(100).price(BigDecimal.ZERO).build();
            case BASIC -> SubscriptionTierConfig.builder()
                    .rateLimit(100).monthlyQuota(1000).price(new BigDecimal("29.99")).build();
            case PREMIUM -> SubscriptionTierConfig.builder()
                    .rateLimit(500).monthlyQuota(10000).price(new BigDecimal("99.99")).build();
            case ENTERPRISE -> SubscriptionTierConfig.builder()
                    .rateLimit(2000).monthlyQuota(50000).price(new BigDecimal("499.99")).build();
        };
    }

    private LocalDateTime calculateExpirationDate(SubscriptionTier tier) {
        return tier == SubscriptionTier.FREE ?
                LocalDateTime.now().plusDays(30) : // Free trial
                LocalDateTime.now().plusMonths(1); // Paid subscriptions
    }

    private BigDecimal calculateProration(Subscription subscription, SubscriptionTier newTier) {
        // Simplified proration calculation
        SubscriptionTierConfig oldConfig = getTierConfig(subscription.getTier());
        SubscriptionTierConfig newConfig = getTierConfig(newTier);

        BigDecimal priceDiff = newConfig.getPrice().subtract(oldConfig.getPrice());

        // Calculate remaining days in current billing period
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = subscription.getExpiresAt();
        long remainingDays = java.time.Duration.between(now, expiresAt).toDays();
        long totalDays = 30; // Assuming monthly billing

        return priceDiff.multiply(BigDecimal.valueOf(remainingDays))
                .divide(BigDecimal.valueOf(totalDays), 2, java.math.RoundingMode.HALF_UP);
    }

    private void renewSubscription(String clientId) {
        Subscription subscription = getActiveSubscription(clientId);

        // Charge for renewal
        SubscriptionTierConfig config = getTierConfig(subscription.getTier());
        paymentService.chargeSubscription(clientId, config.getPrice());

        // Extend expiration date
        subscription.setExpiresAt(subscription.getExpiresAt().plusMonths(1));
        subscription.setUsedQuota(0); // Reset quota
        subscription.setUpdatedAt(LocalDateTime.now());

        subscriptionRepository.save(subscription);
    }

    public Subscription updateSubscription(String clientId, SubscriptionUpdateRequest request) {
        Subscription subscription = subscriptionRepository.findByClientId(clientId)
                .orElseThrow(() -> new SubscriptionNotFoundException(clientId));

        // Validate the update request
        validateUpdateRequest(request);

        // Update fields if they're present in the request
        if (request.getTier() != null) {
            SubscriptionTierConfig config = getTierConfig(request.getTier());
            subscription.setTier(request.getTier());
            subscription.setRateLimitPerHour(config.getRateLimit());
            subscription.setMonthlyQuota(config.getMonthlyQuota());
        }

        if (request.getAutoRenew() != null) {
            subscription.setAutoRenew(request.getAutoRenew());
        }


        subscription.setUpdatedAt(LocalDateTime.now());

        // Save and notify
        Subscription updatedSubscription = subscriptionRepository.save(subscription);
        notificationService.sendUpgradeNotification(updatedSubscription);

        return updatedSubscription;
    }

    private void validateUpdateRequest(SubscriptionUpdateRequest request) {
        if (request.getTier() != null && request.getTier() == SubscriptionTier.FREE) {
            throw new InvalidSubscriptionOperationException("Cannot downgrade to FREE tier");
        }

    }
}