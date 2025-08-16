package com.vericred.creditscore_check.dto;

import lombok.*;
import com.fasterxml.jackson.annotation.JsonProperty;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RateLimitInfo {
    @JsonProperty("limit")
    private Integer limit;

    @JsonProperty("remaining")
    private Integer remaining;

    @JsonProperty("reset_time")
    private Long resetTime;

    @JsonProperty("retry_after")
    private Long retryAfter;
}
