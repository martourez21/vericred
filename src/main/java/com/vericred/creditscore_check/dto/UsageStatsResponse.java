package com.vericred.creditscore_check.dto;

import lombok.*;
import com.fasterxml.jackson.annotation.JsonProperty;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsageStatsResponse {
    @JsonProperty("used_quota")
    private Integer usedQuota;

    @JsonProperty("total_quota")
    private Integer totalQuota;

    @JsonProperty("remaining_quota")
    private Integer remainingQuota;

    @JsonProperty("quota_reset_date")
    private String quotaResetDate;

    @JsonProperty("current_rate_limit")
    private Integer currentRateLimit;
}
