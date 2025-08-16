package com.vericred.creditscore_check.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.vericred.creditscore_check.model.ApiKeyStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiKeyInfo {
    @JsonProperty("key_id")
    private String keyId;

    @JsonProperty("name")
    private String name;

    @JsonProperty("description")
    private String description;

    @JsonProperty("environment")
    private String environment;

    @JsonProperty("status")
    private ApiKeyStatus status;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @JsonProperty("last_used_at")
    private LocalDateTime lastUsedAt;

    @JsonProperty("expires_at")
    private LocalDateTime expiresAt;

    @JsonProperty("masked_key")
    private String maskedKey;

    @JsonProperty("client_id")
    private String clientId;
}