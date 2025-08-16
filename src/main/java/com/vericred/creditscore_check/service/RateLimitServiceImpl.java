package com.vericred.creditscore_check.service;

import com.vericred.creditscore_check.exception.RateLimitExceededException;
import com.vericred.creditscore_check.model.Subscription;
import com.vericred.creditscore_check.repository.SubscriptionRepository;
import com.vericred.creditscore_check.service.usecase.RateLimitService;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.Refill;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class RateLimitServiceImpl implements RateLimitService {

    private final ProxyManager<String> proxyManager;
    private final SubscriptionRepository subscriptionRepository;
    private final Map<String, BucketConfiguration> configurationCache = new ConcurrentHashMap<>();

    @Override
    public boolean isAllowed(String clientId, Integer rateLimitPerHour) {
        BucketConfiguration config = getBucketConfiguration(clientId);
        Bucket bucket = proxyManager.builder().build(clientId, config);
        return bucket.tryConsume(1);
    }

    @Override
    public long getRemainingTokens(String clientId) {
        BucketConfiguration config = getBucketConfiguration(clientId);
        Bucket bucket = proxyManager.builder().build(clientId, config);
        return bucket.getAvailableTokens();
    }

    private BucketConfiguration getBucketConfiguration(String clientId) {
        return configurationCache.computeIfAbsent(clientId, key -> {
            Subscription subscription = subscriptionRepository.findByClientId(clientId)
                    .orElseThrow(() -> new RateLimitExceededException("Invalid client ID"));

            return BucketConfiguration.builder()
                    .addLimit(Bandwidth.classic(
                            subscription.getRateLimitPerHour(),
                            Refill.intervally(subscription.getRateLimitPerHour(), Duration.ofHours(1))))
                    .build();
        });
    }
}