package com.vericred.creditscore_check.controller;

import com.vericred.creditscore_check.dto.SubscriptionRequest;
import com.vericred.creditscore_check.dto.SubscriptionUpdateRequest;
import com.vericred.creditscore_check.dto.UsageSummary;
import com.vericred.creditscore_check.model.Subscription;
import com.vericred.creditscore_check.service.SubscriptionService;
import com.vericred.creditscore_check.service.UsageMetricService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final SubscriptionService subscriptionService;
    private final UsageMetricService usageMetricService;

    @GetMapping("/subscriptions")
    @Operation(summary = "Get all subscriptions", security = @SecurityRequirement(name = "JWT-Auth"))
    public ResponseEntity<List<Subscription>> getAllSubscriptions() {
        return ResponseEntity.ok(subscriptionService.getAllSubscriptions());
    }

    @PostMapping("/subscriptions")
    @Operation(summary = "Create new subscription", security = @SecurityRequirement(name = "JWT-Auth"))
    public ResponseEntity<Subscription> createSubscription(@Valid @RequestBody SubscriptionRequest request) {
        return ResponseEntity.ok(subscriptionService.createSubscription(request));
    }

    @PutMapping("/subscriptions/{clientId}")
    @Operation(summary = "Update subscription", security = @SecurityRequirement(name = "JWT-Auth"))
    public ResponseEntity<Subscription> updateSubscription(
            @PathVariable String clientId,
            @Valid @RequestBody SubscriptionUpdateRequest request) {
        return ResponseEntity.ok(subscriptionService.updateSubscription(clientId, request));
    }

    @GetMapping("/usage")
    @Operation(summary = "Get usage summary", security = @SecurityRequirement(name = "JWT-Auth"))
    public ResponseEntity<UsageSummary> getUsageSummary(
            @RequestParam(required = false) String clientId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(usageMetricService.getUsageSummary(clientId, startDate, endDate));
    }
}
