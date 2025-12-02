package com.aimp.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.Instant;

/**
 * ExecutionJob entity representing execution tracking
 * Tracks both playbook and workflow executions
 */
@Entity
@Table(name = "execution_jobs", indexes = {
    @Index(name = "idx_execution_jobs_status", columnList = "status"),
    @Index(name = "idx_execution_jobs_job_id", columnList = "job_id")
})
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExecutionJob extends BaseEntity {

    @NotBlank(message = "Job ID is required")
    @Column(name = "job_id", nullable = false, unique = true, length = 100)
    private String jobId;

    @Enumerated(EnumType.STRING)
    @Column(name = "execution_type", nullable = false, length = 50)
    private ExecutionType executionType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "playbook_id")
    private Playbook playbook;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id")
    private Workflow workflow;

    @Column(name = "target_servers", nullable = false, columnDefinition = "TEXT")
    private String targetServers; // JSON array of server IDs

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    @Builder.Default
    private ExecutionStatus status = ExecutionStatus.PENDING;

    @Column(name = "start_time")
    private Instant startTime;

    @Column(name = "end_time")
    private Instant endTime;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "initiated_by", length = 100)
    private String initiatedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "approval_status", length = 50)
    private ApprovalStatus approvalStatus;

    @Column(name = "approved_by", length = 100)
    private String approvedBy;

    @Column(name = "approved_at")
    private Instant approvedAt;

    @Column(columnDefinition = "TEXT")
    private String variables; // JSON of execution variables

    /**
     * Execution type enum
     */
    public enum ExecutionType {
        PLAYBOOK,
        WORKFLOW,
        ADHOC
    }

    /**
     * Execution status enum
     */
    public enum ExecutionStatus {
        PENDING,
        WAITING_APPROVAL,
        APPROVED,
        RUNNING,
        SUCCESS,
        FAILED,
        CANCELLED,
        ROLLED_BACK
    }

    /**
     * Approval status enum
     */
    public enum ApprovalStatus {
        PENDING_APPROVAL,
        APPROVED,
        REJECTED,
        NOT_REQUIRED
    }

    /**
     * Calculate duration when execution completes
     */
    public void calculateDuration() {
        if (startTime != null && endTime != null) {
            this.durationSeconds = (int) (endTime.getEpochSecond() - startTime.getEpochSecond());
        }
    }
}
