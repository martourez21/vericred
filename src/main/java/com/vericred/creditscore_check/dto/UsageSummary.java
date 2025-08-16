package com.vericred.creditscore_check.dto;

import lombok.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsageSummary {
    @JsonProperty("total_requests")
    private Integer totalRequests;

    @JsonProperty("successful_requests")
    private Integer successfulRequests;

    @JsonProperty("average_response_time")
    private Double averageResponseTime;

    @JsonProperty("top_endpoints")
    private List<EndpointUsage> topEndpoints;

    @JsonProperty("daily_usage")
    private Map<String, Integer> dailyUsage;

    @JsonProperty("error_rate")
    private Double errorRate;
}
