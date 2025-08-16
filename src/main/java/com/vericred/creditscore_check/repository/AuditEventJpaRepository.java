package com.vericred.creditscore_check.repository;

import com.vericred.creditscore_check.model.AuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface AuditEventJpaRepository extends JpaRepository<AuditEvent, UUID> {

    List<AuditEvent> findByClientIdAndTimestampAfter(String clientId, LocalDateTime timestamp);

    List<AuditEvent> findByEventTypeAndTimestampAfter(String eventType, LocalDateTime timestamp);

    List<AuditEvent> findByClientIdAndEventTypeAndTimestampAfter(String clientId, String eventType, LocalDateTime timestamp);

    long countByClientIdAndEventTypeAndTimestampAfter(String clientId, String eventType, LocalDateTime timestamp);

    @Query("""
        SELECT ae FROM AuditEvent ae 
        WHERE ae.ipAddress = :ipAddress 
        AND ae.eventType = 'AUTH_FAILURE' 
        AND ae.timestamp >= :timestamp
        """)
    List<AuditEvent> findFailedAuthenticationsByIpAndTimestamp(@Param("ipAddress") String ipAddress,
                                                               @Param("timestamp") LocalDateTime timestamp);

    @Query(value = """
        SELECT client_id, COUNT(*) as event_count 
        FROM audit_events 
        WHERE event_type = :eventType 
        AND timestamp >= :from 
        AND timestamp <= :to 
        GROUP BY client_id 
        ORDER BY event_count DESC 
        LIMIT :limit
        """, nativeQuery = true)
    List<Object[]> findTopClientsByEventType(@Param("eventType") String eventType,
                                             @Param("from") LocalDateTime from,
                                             @Param("to") LocalDateTime to,
                                             @Param("limit") int limit);
}
