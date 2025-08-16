package com.vericred.creditscore_check.service;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class SubscriptionTierConfig {
    private Integer rateLimit;
    private Integer monthlyQuota;
    private BigDecimal price;
}
