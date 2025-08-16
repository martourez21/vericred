package com.vericred.creditscore_check.sdk;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vericred.creditscore_check.dto.CreditScoreRequest;
import com.vericred.creditscore_check.dto.CreditScoreResponse;
import com.vericred.creditscore_check.exception.ApiException;
import lombok.Data;
import okhttp3.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

@Data
public class CreditScoringApiClient {

    private final String baseUrl;
    private final String apiKey;
    private final String secretKey;
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    public CreditScoringApiClient(String baseUrl, String apiKey, String secretKey) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.secretKey = secretKey;
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                // You can add interceptors if needed
                .build();
        this.objectMapper = new ObjectMapper();
    }

    public CreditScoreResponse calculateCreditScore(CreditScoreRequest request) throws ApiException {
        String path = "/api/v1/credit-scoring/calculate";
        String timestamp = String.valueOf(Instant.now().getEpochSecond());
        String signature;
        try {
            signature = generateSignature("POST", path, timestamp);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new ApiException("Failed to generate signature", e);
        }

        RequestBody body;
        try {
            body = RequestBody.create(
                    objectMapper.writeValueAsString(request),
                    MediaType.get("application/json")
            );
        } catch (Exception e) {
            throw new ApiException("Failed to serialize request body", e);
        }

        Request httpRequest = new Request.Builder()
                .url(baseUrl + path)
                .post(body)
                .header("X-Api-Key", apiKey)
                .header("X-Signature", signature)
                .header("X-Timestamp", timestamp)
                .header("Content-Type", "application/json")
                .build();

        try (Response response = httpClient.newCall(httpRequest).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                return objectMapper.readValue(response.body().string(), CreditScoreResponse.class);
            } else {
                String errorBody = response.body() != null ? response.body().string() : "empty body";
                throw new ApiException("API call failed: " + response.code() + " - " + errorBody);
            }
        } catch (IOException e) {
            throw new ApiException("Network error", e);
        }
    }

    private String generateSignature(String method, String path, String timestamp) throws NoSuchAlgorithmException, InvalidKeyException {
        String payload = method + path + timestamp;
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(secretKeySpec);
        byte[] rawHmac = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(rawHmac);
    }
}
