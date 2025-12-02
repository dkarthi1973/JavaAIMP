package com.aimp.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * Playbook entity representing automation scripts
 * Supports Ansible, Terraform, PowerShell
 */
@Entity
@Table(name = "playbooks",
       uniqueConstraints = @UniqueConstraint(columnNames = {"name", "version"}),
       indexes = {
           @Index(name = "idx_playbooks_status", columnList = "status"),
           @Index(name = "idx_playbooks_type", columnList = "playbook_type")
       })
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Playbook extends BaseEntity {

    @NotBlank(message = "Playbook name is required")
    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @NotBlank(message = "Playbook content is required")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(name = "playbook_type", nullable = false, length = 50)
    private PlaybookType playbookType;

    @Column(length = 100)
    private String category;

    @Column(length = 50)
    @Builder.Default
    private String version = "1.0.0";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    @Builder.Default
    private PlaybookStatus status = PlaybookStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private Server.Platform platform;

    @Column(length = 1000)
    private String tags; // JSON array

    @Column(name = "validation_status", length = 50)
    private String validationStatus;

    @Column(name = "validation_errors", columnDefinition = "TEXT")
    private String validationErrors; // JSON array

    @Column(name = "ai_generated")
    @Builder.Default
    private Boolean aiGenerated = false;

    @Column(name = "generation_prompt", columnDefinition = "TEXT")
    private String generationPrompt;

    /**
     * Playbook type enum
     */
    public enum PlaybookType {
        ANSIBLE,
        TERRAFORM,
        POWERSHELL,
        SHELL_SCRIPT
    }

    /**
     * Playbook status enum
     */
    public enum PlaybookStatus {
        DRAFT,
        VALIDATING,
        VALIDATED,
        PUBLISHED,
        DEPRECATED,
        FAILED_VALIDATION
    }
}
