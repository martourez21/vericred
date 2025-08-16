package com.vericred.creditscore_check.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RateLimitResult {
    private boolean allowed;
    private int remainingTokens;
    private long retryAfterMs;
    private String limitType;
}
