package com.vericred.creditscore_check.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "subscriptions", indexes = {
        @Index(name = "idx_client_id", columnList = "client_id"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_tier", columnList = "tier")
})
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "client_id", nullable = false, unique = true)
    private String clientId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubscriptionTier tier;

    @Column(name = "rate_limit_per_hour", nullable = false)
    private Integer rateLimitPerHour;

    @Column(name = "monthly_quota", nullable = false)
    private Integer monthlyQuota;

    @Column(name = "used_quota", nullable = false)
    private Integer usedQuota;

    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubscriptionStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "auto_renew", nullable = false)
    private Boolean autoRenew;

    @Column(name = "payment_method_id")
    private String paymentMethodId;

    // Add this method to your Subscription class
    public void incrementUsedQuota() {
        if (this.usedQuota == null) {
            this.usedQuota = 0;
        }
        this.usedQuota++;
    }
}
