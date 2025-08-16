package com.vericred.creditscore_check.events;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class AuthenticationEvent {
    private String clientId;
    private boolean success;
    private String ipAddress;
    private String userAgent;
    private String failureReason;
    private LocalDateTime timestamp;
    private String apiKey;
}
