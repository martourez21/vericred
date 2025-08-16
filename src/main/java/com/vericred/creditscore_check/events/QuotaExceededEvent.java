package com.vericred.creditscore_check.events;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QuotaExceededEvent {
    private String clientId;
    private Integer currentUsage;
    private Integer quotaLimit;
    private boolean hardLimit;
    private LocalDateTime timestamp;
    private String subscriptionTier;

    public QuotaExceededEvent(String clientId, boolean hardLimit) {
        this.clientId = clientId;
        this.hardLimit = hardLimit;
        this.timestamp = LocalDateTime.now();
    }
}
