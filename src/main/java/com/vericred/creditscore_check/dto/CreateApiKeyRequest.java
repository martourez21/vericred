package com.vericred.creditscore_check.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateApiKeyRequest {
    @NotBlank(message = "Name is required")
    private String name;

    private String environment = "production"; // sandbox, production
}
