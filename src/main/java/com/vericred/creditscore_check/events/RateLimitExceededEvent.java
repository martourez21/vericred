package com.vericred.creditscore_check.events;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class RateLimitExceededEvent {
    private String clientId;
    private String endpoint;
    private Integer currentRequests;
    private Integer limit;
    private LocalDateTime timestamp;
    private String limitType;
    private Long retryAfterMs;
}
