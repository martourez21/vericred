package com.vericred.creditscore_check.dto;

import lombok.*;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditScoreResult {
    private Integer score;
    private String category;
    private Map<String, Object> factors;
    private String recommendation;
}
