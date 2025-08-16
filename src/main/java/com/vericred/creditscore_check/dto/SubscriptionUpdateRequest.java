package com.vericred.creditscore_check.dto;

import com.vericred.creditscore_check.model.SubscriptionTier;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionUpdateRequest {

    private String clientId;

    private SubscriptionTier tier;

    private Boolean autoRenew = false;
}
