package com.aimp.domain.repository;

import com.aimp.domain.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

/**
 * JPA Repository for AuditLog entity
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByUserId(String userId);

    List<AuditLog> findByAction(String action);

    List<AuditLog> findByEntityTypeAndEntityId(String entityType, String entityId);

    @Query("SELECT a FROM AuditLog a WHERE a.timestamp >= :startDate AND a.timestamp <= :endDate")
    List<AuditLog> findByDateRange(
        @Param("startDate") Instant startDate,
        @Param("endDate") Instant endDate
    );

    @Query("SELECT a FROM AuditLog a WHERE a.userId = :userId AND a.timestamp >= :startDate")
    List<AuditLog> findByUserIdAfter(
        @Param("userId") String userId,
        @Param("startDate") Instant startDate
    );

    @Query("SELECT a FROM AuditLog a WHERE a.status = 'FAILED' ORDER BY a.timestamp DESC")
    List<AuditLog> findFailedActions();

    @Query("SELECT COUNT(a) FROM AuditLog a WHERE a.userId = :userId AND a.action = :action")
    long countByUserIdAndAction(
        @Param("userId") String userId,
        @Param("action") String action
    );
}
