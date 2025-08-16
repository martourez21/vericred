package com.vericred.creditscore_check.events;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class ApiCallEvent {
    private String clientId;
    private String endpoint;
    private String method;
    private Integer statusCode;
    private Long responseTime;
    private LocalDateTime timestamp;
    private String ipAddress;
    private String userAgent;
    private String errorType;

    public org.springframework.http.HttpStatus getStatus() {
        return org.springframework.http.HttpStatus.valueOf(statusCode);
    }
}
