package com.vericred.creditscore_check.dto;

import lombok.Builder;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonProperty;

@Data
@Builder
public class DeveloperDashboard {
    @JsonProperty("client_id")
    private String clientId;

    @JsonProperty("subscription_tier")
    private String subscriptionTier;

    @JsonProperty("usage_stats")
    private UsageStatsResponse usageStats;

    @JsonProperty("api_keys_count")
    private Integer apiKeysCount;

    @JsonProperty("last_api_call")
    private String lastApiCall;

    @JsonProperty("documentation_links")
    private java.util.Map<String, String> documentationLinks;
}
