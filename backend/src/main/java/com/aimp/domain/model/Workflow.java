package com.aimp.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Workflow entity representing multi-step automation workflows
 * Supports complex orchestration with pre-checks, post-validations, and approvals
 */
@Entity
@Table(name = "workflows",
       uniqueConstraints = @UniqueConstraint(columnNames = {"name", "version"}))
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Workflow extends BaseEntity {

    @NotBlank(message = "Workflow name is required")
    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "workflow_type", nullable = false, length = 50)
    private WorkflowType workflowType;

    @NotBlank(message = "Workflow definition is required")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String definition; // JSON workflow definition

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    @Builder.Default
    private WorkflowStatus status = WorkflowStatus.ACTIVE;

    @Column(length = 50)
    @Builder.Default
    private String version = "1.0.0";

    @OneToMany(mappedBy = "workflow", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("stepOrder ASC")
    @Builder.Default
    private List<WorkflowStep> steps = new ArrayList<>();

    /**
     * Workflow type enum
     */
    public enum WorkflowType {
        SIMPLE,
        COMPLEX,
        CONDITIONAL,
        PARALLEL
    }

    /**
     * Workflow status enum
     */
    public enum WorkflowStatus {
        DRAFT,
        ACTIVE,
        INACTIVE,
        DEPRECATED
    }
}
