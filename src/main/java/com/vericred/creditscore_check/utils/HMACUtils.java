package com.vericred.creditscore_check.utils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

public class HMACUtils {

    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final int HMAC_PREFIX_LENGTH = 8;

    public static String generateHMAC(String secret, String method, String path, String timestamp, String body) {
        try {
            Mac sha256_HMAC = Mac.getInstance(HMAC_SHA256);
            SecretKeySpec secret_key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256);
            sha256_HMAC.init(secret_key);

            String payload = method + path + timestamp + (body != null ? body : "");
            byte[] hashBytes = sha256_HMAC.doFinal(payload.getBytes(StandardCharsets.UTF_8));

            return Base64.getEncoder().encodeToString(hashBytes);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate HMAC signature", e);
        }
    }

    public static String extractHMACPrefix(String apiKey) {
        if (apiKey == null || apiKey.length() < HMAC_PREFIX_LENGTH) {
            throw new IllegalArgumentException("Invalid API key format");
        }
        return apiKey.substring(0, HMAC_PREFIX_LENGTH);
    }

    public static boolean verifyHMAC(String expectedSignature, String actualSignature) {
        return MessageDigest.isEqual(
                expectedSignature.getBytes(StandardCharsets.UTF_8),
                actualSignature.getBytes(StandardCharsets.UTF_8)
        );
    }
}
