package com.vericred.creditscore_check.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vericred.creditscore_check.dto.CreditScoreRequest;
import com.vericred.creditscore_check.dto.CreditScoreResponse;
import com.vericred.creditscore_check.dto.UsageStatsResponse;
import com.vericred.creditscore_check.exception.ApiException;
import okhttp3.*;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

@Slf4j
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
        this.objectMapper = new ObjectMapper();
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(new AuthenticationInterceptor())
                .build();
    }

    public CreditScoreResponse calculateCreditScore(CreditScoreRequest request) throws ApiException {
        try {
            String timestamp = String.valueOf(Instant.now().getEpochSecond());
            String signature = generateSignature("POST", "/api/v1/credit-scoring/calculate", timestamp);

            RequestBody body = RequestBody.create(
                    objectMapper.writeValueAsString(request),
                    MediaType.get("application/json")
            );

            Request httpRequest = new Request.Builder()
                    .url(baseUrl + "/api/v1/credit-scoring/calculate")
                    .post(body)
                    .header("Authorization", "Bearer " + apiKey)
                    .header("X-Signature", signature)
                    .header("X-Timestamp", timestamp)
                    .header("Content-Type", "application/json")
                    .build();

            try (Response response = httpClient.newCall(httpRequest).execute()) {
                if (response.isSuccessful()) {
                    String responseBody = response.body().string();
                    return objectMapper.readValue(responseBody, CreditScoreResponse.class);
                } else {
                    handleErrorResponse(response);
                    return null; // This line won't be reached due to exception
                }
            }
        } catch (IOException | NoSuchAlgorithmException | InvalidKeyException e) {
            throw new ApiException("API call failed", e);
        }
    }

    public UsageStatsResponse getUsageStats() throws ApiException {
        try {
            String timestamp = String.valueOf(Instant.now().getEpochSecond());
            String signature = generateSignature("GET", "/api/v1/developer/usage-stats", timestamp);

            Request request = new Request.Builder()
                    .url(baseUrl + "/api/v1/developer/usage-stats")
                    .get()
                    .header("Authorization", "Bearer " + apiKey)
                    .header("X-Signature", signature)
                    .header("X-Timestamp", timestamp)
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful()) {
                    String responseBody = response.body().string();
                    return objectMapper.readValue(responseBody, UsageStatsResponse.class);
                } else {
                    handleErrorResponse(response);
                    return null;
                }
            }
        } catch (IOException | NoSuchAlgorithmException | InvalidKeyException e) {
            throw new ApiException("Failed to get usage stats", e);
        }
    }

    private String generateSignature(String method, String path, String timestamp)
            throws NoSuchAlgorithmException, InvalidKeyException {
        String payload = method + path + timestamp;
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secretKey.getBytes(), "HmacSHA256"));
        return Base64.getEncoder().encodeToString(mac.doFinal(payload.getBytes()));
    }

    private void handleErrorResponse(Response response) throws ApiException, IOException {
        String errorBody = response.body() != null ? response.body().string() : "Unknown error";

        switch (response.code()) {
            case 401:
                throw new ApiException("Authentication failed: " + errorBody, 401, "AUTHENTICATION_FAILED");
            case 429:
                throw new ApiException("Rate limit exceeded: " + errorBody, 429, "RATE_LIMIT_EXCEEDED");
            case 402:
                throw new ApiException("Quota exceeded: " + errorBody, 402, "QUOTA_EXCEEDED");
            default:
                throw new ApiException("API call failed: " + errorBody, response.code(), "API_ERROR");
        }
    }

    private class AuthenticationInterceptor implements Interceptor {
        @Override
        public Response intercept(Chain chain) throws IOException {
            Request original = chain.request();

            // Add common headers
            Request.Builder builder = original.newBuilder()
                    .header("User-Agent", "CreditScoringApiClient/1.0.0")
                    .header("Accept", "application/json");

            return chain.proceed(builder.build());
        }
    }

}
