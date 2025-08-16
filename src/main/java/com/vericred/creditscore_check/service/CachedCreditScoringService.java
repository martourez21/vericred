package com.vericred.creditscore_check.service;

import com.vericred.creditscore_check.dto.CreditScoreRequest;
import com.vericred.creditscore_check.dto.CreditScoreResponse;
import com.vericred.creditscore_check.service.usecase.CreditScoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CachedCreditScoringService {

    private final CreditScoringService creditScoringService;  // Delegate to real scoring service

    @Cacheable(value = "credit-scores", key = "#request.userId + ':' + #request.hashCode()")
    public CreditScoreResponse calculateCreditScore(CreditScoreRequest request, String clientId) {
        return creditScoringService.calculateCreditScore(request, clientId);
    }

    // Note: No wildcard support by default in cache key eviction.
    // You can evict all cache entries or use a custom cache manager for pattern eviction.
    @CacheEvict(value = "credit-scores", allEntries = true)
    public void evictUserCreditScores(String userId) {
        // This will evict all entries in the "credit-scores" cache.
        // If you want more targeted eviction, implement custom logic depending on cache type.
    }
}
