package com.vericred.creditscore_check.repository;

import com.vericred.creditscore_check.model.ApiKey;
import com.vericred.creditscore_check.model.ApiKeyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ApiKeyRepository extends JpaRepository<ApiKey, UUID> {

    @Query("""
        SELECT ak FROM ApiKey ak 
        JOIN FETCH ak.subscription s 
        WHERE ak.hmacPrefix = :prefix 
        AND ak.status = 'ACTIVE' 
        AND (ak.expiresAt IS NULL OR ak.expiresAt > CURRENT_TIMESTAMP)
        AND s.status = 'ACTIVE'
        """)
    List<ApiKey> findActiveKeysByPrefix(@Param("prefix") String prefix);

    List<ApiKey> findByHmacPrefixAndStatus(String hmacPrefix, ApiKeyStatus status);

    List<ApiKey> findByClientId(String clientId);

    Optional<ApiKey> findByIdAndClientId(UUID id, String clientId);

    @Modifying
    @Query("UPDATE ApiKey ak SET ak.lastUsedAt = CURRENT_TIMESTAMP WHERE ak.id = :id")
    void updateLastUsedTime(@Param("id") UUID id);

    @Query("SELECT COUNT(ak) FROM ApiKey ak WHERE ak.clientId = :clientId AND ak.status = :status")
    long countByClientIdAndStatus(@Param("clientId") String clientId, @Param("status") ApiKeyStatus status);

    @Query("""
        SELECT ak FROM ApiKey ak 
        WHERE ak.expiresAt < :now 
        AND ak.status = 'ACTIVE'
        """)
    List<ApiKey> findExpiredKeys(@Param("now") LocalDateTime now);
}