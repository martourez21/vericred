package com.vericred.creditscore_check.service.usecase;

public interface RateLimitService {

    boolean isAllowed(String clientId, Integer rateLimitPerHour);

    long getRemainingTokens(String clientId);
}
