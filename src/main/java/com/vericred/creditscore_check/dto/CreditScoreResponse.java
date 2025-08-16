package com.vericred.creditscore_check.dto;

import lombok.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditScoreResponse {
    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("credit_score")
    private Integer creditScore;

    @JsonProperty("score_category")
    private String scoreCategory;

    @JsonProperty("factors")
    private Map<String, Object> factors;

    @JsonProperty("timestamp")
    private Instant timestamp;

    @JsonProperty("recommendation")
    private String recommendation;
}
