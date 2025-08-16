package com.vericred.creditscore_check.controller;

import com.vericred.creditscore_check.dto.*;
import com.vericred.creditscore_check.service.DeveloperPortalService;
import com.vericred.creditscore_check.service.UsageMetricService;
import com.vericred.creditscore_check.service.usecase.ApiKeyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/developer")
@Validated
@RequiredArgsConstructor
public class DeveloperPortalController {

    private final DeveloperPortalService developerPortalService;
    private final ApiKeyService apiKeyService;
    private final UsageMetricService usageMetricService;

    @GetMapping("/dashboard")
    public ResponseEntity<DeveloperDashboard> getDashboard(Authentication authentication) {
        String clientId = extractClientId(authentication);
        DeveloperDashboard dashboard = developerPortalService.createDashboard(clientId);
        return ResponseEntity.ok(dashboard);
    }

    @GetMapping("/api-keys")
    public ResponseEntity<List<ApiKeyInfo>> getApiKeys(Authentication authentication) {
        String clientId = extractClientId(authentication);
        List<ApiKeyInfo> apiKeys = apiKeyService.getApiKeysForClient(clientId);
        return ResponseEntity.ok(apiKeys);
    }

    @PostMapping("/api-keys")
    public ResponseEntity<ApiKeyResponse> createApiKey(
            @Valid @RequestBody ApiKeyRequest request,
            Authentication authentication) {

        String clientId = extractClientId(authentication);
        ApiKeyResponse response = apiKeyService.generateApiKey(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/api-keys/{keyId}")
    public ResponseEntity<Void> revokeApiKey(@PathVariable String keyId, Authentication authentication) {
        String clientId = extractClientId(authentication);
        apiKeyService.revokeApiKey(keyId, clientId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/usage")
    public ResponseEntity<UsageSummary> getUsageAnalytics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            Authentication authentication) {

        String clientId = extractClientId(authentication);
        UsageSummary analytics = usageMetricService.getUsageSummary(clientId, from, to);
        return ResponseEntity.ok(analytics);
    }

    @GetMapping("/sandbox/test-data")
    public ResponseEntity<List<TestDataSet>> getSandboxTestData() {
        List<TestDataSet> testData = developerPortalService.getSandboxTestData();
        return ResponseEntity.ok(testData);
    }

    @PostMapping("/sandbox/reset")
    public ResponseEntity<Void> resetSandboxData(Authentication authentication) {
        String clientId = extractClientId(authentication);
        developerPortalService.resetSandboxData(clientId);
        return ResponseEntity.noContent().build();
    }

    private String extractClientId(Authentication authentication) {
        if (authentication == null) {
            return null;
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        } else if (principal instanceof String) {
            return (String) principal;
        }

        return authentication.getName();
    }
}
