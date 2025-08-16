package com.vericred.creditscore_check.repository;

import com.vericred.creditscore_check.model.UsageMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface UsageMetricRepository extends JpaRepository<UsageMetric, UUID> {

    List<UsageMetric> findByClientIdAndTimestampBetween(String clientId, LocalDateTime start, LocalDateTime end);

    List<UsageMetric> findByClientIdAndTimestampAfter(String clientId, LocalDateTime timestamp);

    @Query("""
        SELECT um FROM UsageMetric um 
        WHERE um.clientId = :clientId 
        AND um.timestamp >= :from 
        AND um.timestamp <= :to 
        ORDER BY um.timestamp DESC
        """)
    List<UsageMetric> findUsageInPeriod(@Param("clientId") String clientId,
                                        @Param("from") LocalDateTime from,
                                        @Param("to") LocalDateTime to);

    @Query(value = """
        SELECT endpoint, COUNT(*) as usage_count, AVG(response_time_ms) as avg_response_time
        FROM usage_metrics 
        WHERE client_id = :clientId 
        AND timestamp >= :from 
        AND timestamp <= :to 
        GROUP BY endpoint 
        ORDER BY usage_count DESC 
        LIMIT :limit
        """, nativeQuery = true)
    List<Object[]> findTopEndpointsByUsage(@Param("clientId") String clientId,
                                           @Param("from") LocalDateTime from,
                                           @Param("to") LocalDateTime to,
                                           @Param("limit") int limit);

    @Query(value = """
        SELECT DATE(timestamp) as usage_date, COUNT(*) as daily_count
        FROM usage_metrics 
        WHERE client_id = :clientId 
        AND timestamp >= :from 
        AND timestamp <= :to 
        GROUP BY DATE(timestamp) 
        ORDER BY usage_date
        """, nativeQuery = true)
    List<Object[]> findDailyUsageBreakdown(@Param("clientId") String clientId,
                                           @Param("from") LocalDateTime from,
                                           @Param("to") LocalDateTime to);

    @Query("SELECT COUNT(um) FROM UsageMetric um WHERE um.clientId = :clientId AND um.timestamp >= :timestamp")
    long countByClientIdAndTimestampAfter(@Param("clientId") String clientId, @Param("timestamp") LocalDateTime timestamp);

    @Query("""
        SELECT AVG(um.responseTimeMs) FROM UsageMetric um 
        WHERE um.clientId = :clientId 
        AND um.timestamp >= :from 
        AND um.timestamp <= :to
        """)
    Double findAverageResponseTime(@Param("clientId") String clientId,
                                   @Param("from") LocalDateTime from,
                                   @Param("to") LocalDateTime to);

    @Query("""
        SELECT COUNT(um) FROM UsageMetric um 
        WHERE um.clientId = :clientId 
        AND um.statusCode >= 400 
        AND um.timestamp >= :from 
        AND um.timestamp <= :to
        """)
    long countErrorsByClientIdInPeriod(@Param("clientId") String clientId,
                                       @Param("from") LocalDateTime from,
                                       @Param("to") LocalDateTime to);
}
