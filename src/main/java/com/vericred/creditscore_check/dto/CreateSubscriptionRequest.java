package com.vericred.creditscore_check.dto;

import com.vericred.creditscore_check.model.SubscriptionTier;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSubscriptionRequest {
    @NotBlank(message = "Client ID is required")
    private String clientId;

    @NotNull(message = "Subscription tier is required")
    private SubscriptionTier tier;

    private Boolean autoRenew = false;
}
