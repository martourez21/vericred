package com.vericred.creditscore_check.dto;

import lombok.*;
import com.fasterxml.jackson.annotation.JsonProperty;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EndpointUsage {
    @JsonProperty("endpoint")
    private String endpoint;

    @JsonProperty("count")
    private Integer count;

    @JsonProperty("avg_response_time")
    private Double avgResponseTime;
}
