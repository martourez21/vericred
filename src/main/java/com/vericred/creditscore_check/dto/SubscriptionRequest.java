package com.vericred.creditscore_check.dto;


import com.vericred.creditscore_check.model.SubscriptionTier;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SubscriptionRequest {
    @NotNull(message = "Client ID is required")
    private String clientId;

    @NotNull(message = "Tier is required")
    private SubscriptionTier tier;

    private Boolean autoRenew = false;
}
