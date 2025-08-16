package com.vericred.creditscore_check.controller;

import com.vericred.creditscore_check.dto.CreditScoreRequest;
import com.vericred.creditscore_check.dto.CreditScoreResponse;
import com.vericred.creditscore_check.security.ApiKeyAuthentication;
import com.vericred.creditscore_check.service.usecase.CreditScoringService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/credit-scoring")
@RequiredArgsConstructor
public class CreditScoringController {

    private final CreditScoringService creditScoringService;

    @PostMapping("/calculate")
    @Operation(summary = "Calculate credit score", security = @SecurityRequirement(name = "HMAC-Auth"))
    public ResponseEntity<CreditScoreResponse> calculateCreditScore(
            @Valid @RequestBody CreditScoreRequest request,
            Authentication authentication) {

        String clientId = ((ApiKeyAuthentication) authentication).getClientId();
        CreditScoreResponse response = creditScoringService.calculateCreditScore(request, clientId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    @Operation(summary = "Health check endpoint")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Service is healthy");
    }
}