package com.vericred.creditscore_check.service;

import com.vericred.creditscore_check.dto.AuthRequest;
import com.vericred.creditscore_check.dto.TokenResponse;
import com.vericred.creditscore_check.exception.InvalidTokenException;
import com.vericred.creditscore_check.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

    private final JwtTokenProvider jwtTokenProvider;

    public TokenResponse authenticate(AuthRequest request) {
        // In a real implementation, you'd validate credentials against a user store
        // For now, we'll use a simple validation
        if ("admin".equals(request.getUsername()) && "password".equals(request.getPassword())) {
            String clientId = "admin";
            Set<String> roles = Set.of("ROLE_ADMIN", "ROLE_API_USER");

            String accessToken = jwtTokenProvider.createAccessToken(clientId, roles);
            String refreshToken = jwtTokenProvider.createRefreshToken(clientId);

            return TokenResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(900L) // 15 minutes
                    .build();
        }

        throw new InvalidTokenException("Invalid credentials");
    }

    public TokenResponse refreshToken(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new InvalidTokenException("Invalid refresh token");
        }

        String clientId = jwtTokenProvider.extractClientId(refreshToken);
        Set<String> roles = Set.of("ROLE_API_USER"); // Get from user store in real implementation

        String newAccessToken = jwtTokenProvider.createAccessToken(clientId, roles);
        String newRefreshToken = jwtTokenProvider.createRefreshToken(clientId);

        // Revoke old refresh token
        jwtTokenProvider.revokeToken(refreshToken);

        return TokenResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(900L)
                .build();
    }

    public void logout(String token) {
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        jwtTokenProvider.revokeToken(token);
    }
}