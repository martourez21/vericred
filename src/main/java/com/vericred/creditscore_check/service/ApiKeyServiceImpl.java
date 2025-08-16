package com.vericred.creditscore_check.service;

import com.vericred.creditscore_check.dto.ApiKeyInfo;
import com.vericred.creditscore_check.dto.ApiKeyRequest;
import com.vericred.creditscore_check.dto.ApiKeyResponse;
import com.vericred.creditscore_check.exception.ResourceNotFoundException;
import com.vericred.creditscore_check.model.ApiKey;
import com.vericred.creditscore_check.model.ApiKeyStatus;
import com.vericred.creditscore_check.model.Subscription;
import com.vericred.creditscore_check.repository.ApiKeyRepository;
import com.vericred.creditscore_check.repository.SubscriptionRepository;
import com.vericred.creditscore_check.service.usecase.ApiKeyService;
import com.vericred.creditscore_check.utils.HMACUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApiKeyServiceImpl implements ApiKeyService {

    private static final String API_KEY_PREFIX = "csa_";
    private static final int API_KEY_LENGTH = 32;
    private static final int SECRET_KEY_LENGTH = 64;
    private static final int HMAC_PREFIX_LENGTH = 8;
    private static final int MAX_KEYS_PER_CLIENT = 5;

    private final ApiKeyRepository apiKeyRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public ApiKeyResponse generateApiKey(ApiKeyRequest request) {
        validateApiKeyRequest(request);
        checkApiKeyQuota(request.getClientId());

        Subscription subscription = subscriptionRepository.findByClientId(request.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found for client: " + request.getClientId()));

        String rawApiKey = generateSecureApiKey();
        String rawSecretKey = generateSecureSecretKey();
        String hmacPrefix = HMACUtils.extractHMACPrefix(rawApiKey);

        ApiKey apiKey = ApiKey.builder()
                .clientId(request.getClientId())
                .hmacPrefix(hmacPrefix)
                .keyHash(hashKey(rawApiKey))
                .secretKeyHash(hashKey(rawSecretKey))
                .status(ApiKeyStatus.ACTIVE)
                .subscription(subscription)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusYears(1))
                .description(request.getDescription())
                .environment(request.getEnvironment())
                //.createdBy(request.getRequestedBy())
                .lastUsedAt(null)
                .build();

        apiKeyRepository.save(apiKey);
        cacheApiKey(apiKey);

        ApiKeyResponse response = ApiKeyResponse.builder()
                .apiKey(rawApiKey)
                .secretKey(rawSecretKey)
                .clientId(request.getClientId())
                .expiresAt(apiKey.getExpiresAt())
                .build();

        //notificationService.sendApiKeyGeneratedNotification(response);
        return response;
    }

    @Override
    public Optional<ApiKey> validateApiKey(String rawApiKey) {
        if (rawApiKey == null || rawApiKey.isBlank()) {
            return Optional.empty();
        }

        String hmacPrefix = HMACUtils.extractHMACPrefix(rawApiKey);

        // Try cache first
        ApiKey cachedKey = getCachedApiKey(hmacPrefix);
        if (cachedKey != null && verifyKey(rawApiKey, cachedKey.getKeyHash())) {
            if (isKeyValid(cachedKey)) {
                updateLastUsage(cachedKey.getId());
                return Optional.of(cachedKey);
            }
            return Optional.empty();
        }

        // Fallback to database
        Optional<ApiKey> validKey = apiKeyRepository.findByHmacPrefixAndStatus(hmacPrefix, ApiKeyStatus.ACTIVE)
                .stream()
                .filter(key -> verifyKey(rawApiKey, key.getKeyHash()))
                .filter(this::isKeyValid)
                .findFirst();

        validKey.ifPresent(key -> {
            updateLastUsage(key.getId());
            cacheApiKey(key);
        });

        return validKey;
    }

    @Override
    public List<ApiKeyInfo> getApiKeysForClient(String clientId) {
        if (clientId == null || clientId.isBlank()) {
            throw new IllegalArgumentException("Client ID cannot be empty");
        }
        return apiKeyRepository.findByClientId(clientId).stream()
                .map(this::toApiKeyInfo)
                .toList();
    }

    @Override
    @Transactional
    public void revokeApiKey(String keyId, String clientId) {
        if (keyId == null || keyId.isBlank() || clientId == null || clientId.isBlank()) {
            throw new IllegalArgumentException("Key ID and Client ID cannot be empty");
        }

        ApiKey apiKey = apiKeyRepository.findByIdAndClientId(UUID.fromString(keyId), clientId)
                .orElseThrow(() -> new ResourceNotFoundException("API key not found"));

        apiKey.setStatus(ApiKeyStatus.REVOKED);
        apiKeyRepository.save(apiKey);
        redisTemplate.delete("api_key:" + apiKey.getHmacPrefix());
        //notificationService.sendApiKeyRevokedNotification(apiKey);
    }

    @Override
    public ApiKey findByIdAndClientId(UUID uuid, String clientId) {
        if (uuid == null || clientId == null || clientId.isBlank()) {
            throw new IllegalArgumentException("UUID and Client ID cannot be empty");
        }
        return apiKeyRepository.findByIdAndClientId(uuid, clientId)
                .orElseThrow(() -> new ResourceNotFoundException("API key not found"));
    }

    private ApiKeyInfo toApiKeyInfo(ApiKey apiKey) {
        return ApiKeyInfo.builder()
                .keyId(apiKey.getId().toString())
                .description(apiKey.getDescription())
                .environment(apiKey.getEnvironment())
                .createdAt(apiKey.getCreatedAt())
                .expiresAt(apiKey.getExpiresAt())
                .status(apiKey.getStatus())
                .lastUsedAt(apiKey.getLastUsedAt())
                .build();
    }

    private String generateSecureApiKey() {
        return API_KEY_PREFIX + RandomStringUtils.randomAlphanumeric(API_KEY_LENGTH);
    }

    private String generateSecureSecretKey() {
        return RandomStringUtils.randomAlphanumeric(SECRET_KEY_LENGTH);
    }

    private String hashKey(String key) {
        return BCrypt.hashpw(key, BCrypt.gensalt(12));
    }

    private boolean verifyKey(String rawKey, String hashedKey) {
        try {
            return BCrypt.checkpw(rawKey, hashedKey);
        } catch (Exception e) {
            log.error("Error verifying key", e);
            return false;
        }
    }

    private void cacheApiKey(ApiKey apiKey) {
        try {
            String cacheKey = "api_key:" + apiKey.getHmacPrefix();
            redisTemplate.opsForValue().set(cacheKey, apiKey);
            redisTemplate.expire(cacheKey, Duration.ofDays(1));
        } catch (Exception e) {
            log.error("Error caching API key", e);
        }
    }

    private ApiKey getCachedApiKey(String hmacPrefix) {
        try {
            String cacheKey = "api_key:" + hmacPrefix;
            return (ApiKey) redisTemplate.opsForValue().get(cacheKey);
        } catch (Exception e) {
            log.error("Error getting cached API key", e);
            return null;
        }
    }

    private boolean isKeyValid(ApiKey apiKey) {
        return apiKey != null &&
                apiKey.getStatus() == ApiKeyStatus.ACTIVE &&
                (apiKey.getExpiresAt() == null || apiKey.getExpiresAt().isAfter(LocalDateTime.now()));
    }

    @Retryable(value = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 100))
    private void updateLastUsage(UUID keyId) {
        apiKeyRepository.updateLastUsedTime(keyId);
    }

    private void validateApiKeyRequest(ApiKeyRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }
        if (request.getClientId() == null || request.getClientId().isBlank()) {
            throw new IllegalArgumentException("Client ID cannot be empty");
        }
        if (request.getEnvironment() == null || request.getEnvironment().isBlank()) {
            throw new IllegalArgumentException("Environment must be specified");
        }
//        if (request.getRequestedBy() == null || request.getRequestedBy().isBlank()) {
//            throw new IllegalArgumentException("Requested by must be specified");
//        }
    }

    private void checkApiKeyQuota(String clientId) {
        long activeKeyCount = apiKeyRepository.countByClientIdAndStatus(clientId, ApiKeyStatus.ACTIVE);
        if (activeKeyCount >= MAX_KEYS_PER_CLIENT) {
            throw new IllegalStateException("Maximum number of API keys (" + MAX_KEYS_PER_CLIENT + ") reached for client");
        }
    }
}