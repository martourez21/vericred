package com.vericred.creditscore_check.repository;

import com.vericred.creditscore_check.model.Subscription;
import com.vericred.creditscore_check.model.SubscriptionStatus;
import com.vericred.creditscore_check.model.SubscriptionTier;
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
public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {

    Optional<Subscription> findByClientIdAndStatus(String clientId, SubscriptionStatus status);

    Optional<Subscription> findByClientId(String clientId);

    List<Subscription> findByExpiresAtBetweenAndStatus(LocalDateTime start, LocalDateTime end, SubscriptionStatus status);

    List<Subscription> findByStatusAndExpiresAtBefore(SubscriptionStatus status, LocalDateTime dateTime);

    @Modifying
    @Query("UPDATE Subscription s SET s.usedQuota = s.usedQuota + :amount WHERE s.clientId = :clientId")
    void incrementUsedQuota(@Param("clientId") String clientId, @Param("amount") int amount);

    @Modifying
    @Query("UPDATE Subscription s SET s.usedQuota = 0 WHERE s.id = :id")
    void resetQuota(@Param("id") UUID id);

    @Query("""
        SELECT s FROM Subscription s 
        WHERE s.tier = :tier 
        AND s.status = 'ACTIVE' 
        AND s.expiresAt > CURRENT_TIMESTAMP
        """)
    List<Subscription> findActiveSubscriptionsByTier(@Param("tier") SubscriptionTier tier);

    @Query("SELECT COUNT(s) FROM Subscription s WHERE s.status = 'ACTIVE'")
    long countActiveSubscriptions();
}