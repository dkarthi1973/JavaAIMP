package com.aimp.domain.repository;

import com.aimp.domain.model.ExecutionJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for ExecutionJob entity
 */
@Repository
public interface ExecutionJobRepository extends JpaRepository<ExecutionJob, Long> {

    Optional<ExecutionJob> findByJobId(String jobId);

    List<ExecutionJob> findByStatus(ExecutionJob.ExecutionStatus status);

    List<ExecutionJob> findByInitiatedBy(String initiatedBy);

    @Query("SELECT e FROM ExecutionJob e WHERE e.status IN ('PENDING', 'RUNNING')")
    List<ExecutionJob> findActiveExecutions();

    @Query("SELECT e FROM ExecutionJob e WHERE e.status = 'WAITING_APPROVAL'")
    List<ExecutionJob> findPendingApprovals();

    @Query("SELECT e FROM ExecutionJob e WHERE e.createdAt >= :startDate AND e.createdAt <= :endDate")
    List<ExecutionJob> findByDateRange(
        @Param("startDate") Instant startDate,
        @Param("endDate") Instant endDate
    );

    @Query("SELECT e FROM ExecutionJob e WHERE e.executionType = :type AND e.status = :status")
    List<ExecutionJob> findByTypeAndStatus(
        @Param("type") ExecutionJob.ExecutionType type,
        @Param("status") ExecutionJob.ExecutionStatus status
    );

    @Query("SELECT COUNT(e) FROM ExecutionJob e WHERE e.status = :status")
    long countByStatus(@Param("status") ExecutionJob.ExecutionStatus status);

    @Query("SELECT e FROM ExecutionJob e WHERE e.playbook.id = :playbookId ORDER BY e.createdAt DESC")
    List<ExecutionJob> findByPlaybookId(@Param("playbookId") Long playbookId);
}
