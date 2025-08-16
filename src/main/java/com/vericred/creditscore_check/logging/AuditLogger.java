package com.vericred.creditscore_check.logging;

import com.vericred.creditscore_check.events.ApiCallEvent;
import com.vericred.creditscore_check.events.AuthenticationEvent;
import com.vericred.creditscore_check.model.AuditEvent;
import com.vericred.creditscore_check.repository.AuditEventJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

@Component
@Slf4j
@RequiredArgsConstructor
public class AuditLogger {

    private final AuditEventJpaRepository auditEventRepository;
    //private final AlertService alertService;

    @EventListener
    @Async
    public void handleApiCall(ApiCallEvent event) {
        AuditEvent auditEvent = AuditEvent.builder()
                .eventType("API_CALL")
                .clientId(event.getClientId())
                .endpoint(event.getEndpoint())
                .method(event.getMethod())
                .statusCode(event.getStatusCode())
                .responseTime(event.getResponseTime())
                .ipAddress(event.getIpAddress())
                .userAgent(event.getUserAgent())
                .timestamp(event.getTimestamp())
                .build();

        auditEventRepository.save(auditEvent);
    }

    @EventListener
    @Async
    public void handleAuthenticationEvent(AuthenticationEvent event) {
        AuditEvent auditEvent = AuditEvent.builder()
                .eventType(event.isSuccess() ? "AUTH_SUCCESS" : "AUTH_FAILURE")
                .clientId(event.getClientId())
                .ipAddress(event.getIpAddress())
                .failureReason(event.getFailureReason())
                .timestamp(event.getTimestamp())
                .build();

        auditEventRepository.save(auditEvent);

        if (!event.isSuccess()) {
            checkForSuspiciousActivity(event.getClientId(), event.getIpAddress());
        }
    }

    private void checkForSuspiciousActivity(String clientId, String ipAddress) {
        LocalDateTime since = LocalDateTime.now().minusMinutes(15);
        long failedAttempts = auditEventRepository
                .countByClientIdAndEventTypeAndTimestampAfter(clientId, "AUTH_FAILURE", since);

        if (failedAttempts > 5) {
            temporarilyBlockClient(clientId, Duration.ofMinutes(30));

//            alertService.sendSecurityAlert(
//                    "Multiple authentication failures for client: " + clientId + " from IP: " + ipAddress
//            );
        }
    }

    private void temporarilyBlockClient(String clientId, Duration duration) {
        // TODO: Implement client blocking logic here
        log.warn("Temporarily blocking client {} for {} minutes due to suspicious activity", clientId, duration.toMinutes());
        // e.g., update DB flag, call external service, cache blocking info, etc.
    }
}
