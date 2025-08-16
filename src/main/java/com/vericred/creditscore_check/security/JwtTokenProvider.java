package com.vericred.creditscore_check.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class JwtTokenProvider {

    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${jwt.access-token-validity:900}") // 15 minutes
    private long accessTokenValidityInSeconds;

    @Value("${jwt.refresh-token-validity:604800}") // 7 days
    private long refreshTokenValidityInSeconds;

    @Value("${jwt.secret:mySecretKey}")
    private String jwtSecret;

    public String createAccessToken(String clientId, Set<String> roles) {
        Date now = new Date();
        Date validity = new Date(now.getTime() + accessTokenValidityInSeconds * 1000);

        return Jwts.builder()
                .setSubject(clientId)
                .setIssuedAt(now)
                .setExpiration(validity)
                .setId(UUID.randomUUID().toString())
                .claim("roles", roles)
                .claim("type", "access")
                .signWith(getSigningKey())
                .compact();
    }

    public String createRefreshToken(String clientId) {
        Date now = new Date();
        Date validity = new Date(now.getTime() + refreshTokenValidityInSeconds * 1000);

        String refreshToken = Jwts.builder()
                .setSubject(clientId)
                .setIssuedAt(now)
                .setExpiration(validity)
                .setId(UUID.randomUUID().toString())
                .claim("type", "refresh")
                .signWith(getSigningKey())
                .compact();

        // Store refresh token in Redis
        storeRefreshToken(clientId, refreshToken);

        return refreshToken;
    }

    public boolean validateToken(String token) {
        try {
            Jws<Claims> claims = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);

            // Check if token is revoked
            String jti = claims.getBody().getId();
            Boolean isRevoked = redisTemplate.opsForSet().isMember("revoked_tokens", jti);

            return !Boolean.TRUE.equals(isRevoked);
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }

    public String extractClientId(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public void revokeToken(String token) {
        String jti = extractJti(token);
        redisTemplate.opsForSet().add("revoked_tokens", jti);
        redisTemplate.expire("revoked_tokens", Duration.ofDays(7));
    }

    private String extractJti(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getId();
    }

    private void storeRefreshToken(String clientId, String refreshToken) {
        redisTemplate.opsForValue().set(
                "refresh_token:" + clientId,
                refreshToken,
                Duration.ofSeconds(refreshTokenValidityInSeconds)
        );
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }
}