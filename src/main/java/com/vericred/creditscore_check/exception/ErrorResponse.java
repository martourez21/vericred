package com.vericred.creditscore_check.exception;

import lombok.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {
    @JsonProperty("error")
    private String error;

    @JsonProperty("message")
    private String message;

    @JsonProperty("status_code")
    private Integer statusCode;

    @JsonProperty("timestamp")
    private Instant timestamp;

    @JsonProperty("path")
    private String path;

    @JsonProperty("retry_after_ms")
    private Long retryAfterMs;

    @JsonProperty("quota_reset_date")
    private LocalDateTime quotaResetDate;

    @JsonProperty("details")
    private Map<String, Object> details;
}