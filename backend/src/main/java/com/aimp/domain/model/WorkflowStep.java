package com.aimp.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * WorkflowStep entity representing individual steps within a workflow
 */
@Entity
@Table(name = "workflow_steps",
       uniqueConstraints = @UniqueConstraint(columnNames = {"workflow_id", "step_order"}))
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkflowStep extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id", nullable = false)
    private Workflow workflow;

    @Column(name = "step_order", nullable = false)
    private Integer stepOrder;

    @NotBlank(message = "Step name is required")
    @Column(name = "step_name", nullable = false)
    private String stepName;

    @Enumerated(EnumType.STRING)
    @Column(name = "step_type", nullable = false, length = 50)
    private StepType stepType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "playbook_id")
    private Playbook playbook;

    @Column(columnDefinition = "TEXT")
    private String configuration; // JSON configuration

    @Column(name = "retry_count")
    @Builder.Default
    private Integer retryCount = 0;

    @Column(name = "timeout_seconds")
    @Builder.Default
    private Integer timeoutSeconds = 3600;

    @Enumerated(EnumType.STRING)
    @Column(name = "on_failure", length = 50)
    @Builder.Default
    private FailureAction onFailure = FailureAction.STOP;

    /**
     * Step type enum
     */
    public enum StepType {
        PLAYBOOK,
        APPROVAL,
        VALIDATION,
        CONDITIONAL,
        NOTIFICATION,
        WAIT
    }

    /**
     * Failure action enum
     */
    public enum FailureAction {
        STOP,
        CONTINUE,
        ROLLBACK
    }
}
