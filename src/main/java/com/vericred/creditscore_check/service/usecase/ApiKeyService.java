package com.vericred.creditscore_check.service.usecase;

import com.vericred.creditscore_check.dto.ApiKeyInfo;
import com.vericred.creditscore_check.dto.ApiKeyRequest;
import com.vericred.creditscore_check.dto.ApiKeyResponse;
import com.vericred.creditscore_check.model.ApiKey;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApiKeyService {
    ApiKeyResponse generateApiKey(ApiKeyRequest request);

    Optional<ApiKey> validateApiKey(String rawApiKey);

    List<ApiKeyInfo> getApiKeysForClient(String clientId);

    ApiKey findByIdAndClientId(UUID uuid, String clientId);

    void revokeApiKey(String keyId, String clientId);
}