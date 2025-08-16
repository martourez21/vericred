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
@Table(name = "api_keys", indexes = {
        @Index(name = "idx_hmac_prefix", columnList = "hmac_prefix"),
        @Index(name = "idx_client_id", columnList = "client_id"),
        @Index(name = "idx_status", columnList = "status")
})
public class ApiKey {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "client_id", nullable = false, unique = true)
    private String clientId;

    @Column(name = "hmac_prefix", nullable = false, length = 8)
    private String hmacPrefix;

    @Column(name = "key_hash", nullable = false)
    private String keyHash;

    @Column(name = "secret_key_hash", nullable = false)
    private String secretKeyHash;

    @Enumerated(EnumType.STRING)
    private ApiKeyStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscription_id")
    private Subscription subscription;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "last_used_at")
    private LocalDateTime lastUsedAt;

    private String description;

    @Column(nullable = false)
    private String environment;
}