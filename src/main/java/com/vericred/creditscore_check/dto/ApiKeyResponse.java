package com.vericred.creditscore_check.dto;

import lombok.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiKeyResponse {
    @JsonProperty("api_key")
    private String apiKey;

    @JsonProperty("secret_key")
    private String secretKey;

    @JsonProperty("client_id")
    private String clientId;

    @JsonProperty("expires_at")
    private LocalDateTime expiresAt;

    @JsonProperty("environment")
    private String environment;

    @JsonProperty("name")
    private String name;
}
