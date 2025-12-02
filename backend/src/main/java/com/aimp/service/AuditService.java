package com.aimp.service;

import com.aimp.domain.model.AuditLog;
import com.aimp.domain.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Service for audit logging and compliance tracking
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    /**
     * Log an action asynchronously
     */
    @Async
    @Transactional
    public void logAction(String action, String entityType, String entityId, String details) {
        try {
            String userId = getCurrentUserId();

            AuditLog auditLog = AuditLog.builder()
                .userId(userId)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .status("SUCCESS")
                .details(details)
                .timestamp(Instant.now())
                .build();

            auditLogRepository.save(auditLog);
            log.debug("Audit log created: {} by user {}", action, userId);
        } catch (Exception e) {
            log.error("Failed to create audit log", e);
        }
    }

    /**
     * Log a failed action
     */
    @Async
    @Transactional
    public void logFailure(String action, String entityType, String entityId, String error) {
        try {
            String userId = getCurrentUserId();

            AuditLog auditLog = AuditLog.builder()
                .userId(userId)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .status("FAILED")
                .error(error)
                .timestamp(Instant.now())
                .build();

            auditLogRepository.save(auditLog);
            log.debug("Audit log created for failure: {} by user {}", action, userId);
        } catch (Exception e) {
            log.error("Failed to create audit log for failure", e);
        }
    }

    /**
     * Get audit logs for a user
     */
    public List<AuditLog> getAuditLogsForUser(String userId) {
        log.debug("Fetching audit logs for user: {}", userId);
        return auditLogRepository.findByUserId(userId);
    }

    /**
     * Get audit logs for an entity
     */
    public List<AuditLog> getAuditLogsForEntity(String entityType, String entityId) {
        log.debug("Fetching audit logs for entity: {} {}", entityType, entityId);
        return auditLogRepository.findByEntityTypeAndEntityId(entityType, entityId);
    }

    /**
     * Get audit logs by date range
     */
    public List<AuditLog> getAuditLogsByDateRange(Instant startDate, Instant endDate) {
        log.debug("Fetching audit logs from {} to {}", startDate, endDate);
        return auditLogRepository.findByDateRange(startDate, endDate);
    }

    /**
     * Get failed actions
     */
    public List<AuditLog> getFailedActions() {
        log.debug("Fetching failed actions");
        return auditLogRepository.findFailedActions();
    }

    /**
     * Get current user ID from security context
     */
    private String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return "SYSTEM";
    }
}
