package com.aimp.service;

import com.aimp.domain.model.Workflow;
import com.aimp.domain.model.WorkflowStep;
import com.aimp.domain.repository.WorkflowRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for managing workflows
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowService {

    private final WorkflowRepository workflowRepository;
    private final AuditService auditService;

    /**
     * Get all workflows
     */
    public List<Workflow> getAllWorkflows() {
        log.debug("Fetching all workflows");
        return workflowRepository.findAll();
    }

    /**
     * Get workflow by ID
     */
    public Workflow getWorkflowById(Long id) {
        log.debug("Fetching workflow by id: {}", id);
        return workflowRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Workflow not found: " + id));
    }

    /**
     * Get active workflows
     */
    public List<Workflow> getActiveWorkflows() {
        log.debug("Fetching active workflows");
        return workflowRepository.findActiveWorkflows();
    }

    /**
     * Create workflow
     */
    @Transactional
    public Workflow createWorkflow(Workflow workflow) {
        log.info("Creating workflow: {}", workflow.getName());

        workflow.setStatus(Workflow.WorkflowStatus.DRAFT);
        Workflow saved = workflowRepository.save(workflow);

        auditService.logAction("WORKFLOW_CREATED", "Workflow", saved.getId().toString(),
            "Created workflow: " + saved.getName());

        return saved;
    }

    /**
     * Update workflow
     */
    @Transactional
    public Workflow updateWorkflow(Long id, Workflow updatedWorkflow) {
        log.info("Updating workflow: {}", id);

        Workflow existing = getWorkflowById(id);

        if (updatedWorkflow.getName() != null) {
            existing.setName(updatedWorkflow.getName());
        }
        if (updatedWorkflow.getDescription() != null) {
            existing.setDescription(updatedWorkflow.getDescription());
        }
        if (updatedWorkflow.getDefinition() != null) {
            existing.setDefinition(updatedWorkflow.getDefinition());
        }

        Workflow saved = workflowRepository.save(existing);
        auditService.logAction("WORKFLOW_UPDATED", "Workflow", id.toString(),
            "Updated workflow: " + existing.getName());

        return saved;
    }

    /**
     * Activate workflow
     */
    @Transactional
    public Workflow activateWorkflow(Long id) {
        log.info("Activating workflow: {}", id);

        Workflow workflow = getWorkflowById(id);
        workflow.setStatus(Workflow.WorkflowStatus.ACTIVE);

        Workflow saved = workflowRepository.save(workflow);
        auditService.logAction("WORKFLOW_ACTIVATED", "Workflow", id.toString(),
            "Activated workflow: " + workflow.getName());

        return saved;
    }

    /**
     * Deactivate workflow
     */
    @Transactional
    public Workflow deactivateWorkflow(Long id) {
        log.info("Deactivating workflow: {}", id);

        Workflow workflow = getWorkflowById(id);
        workflow.setStatus(Workflow.WorkflowStatus.INACTIVE);

        Workflow saved = workflowRepository.save(workflow);
        auditService.logAction("WORKFLOW_DEACTIVATED", "Workflow", id.toString(),
            "Deactivated workflow: " + workflow.getName());

        return saved;
    }

    /**
     * Delete workflow
     */
    @Transactional
    public void deleteWorkflow(Long id) {
        log.info("Deleting workflow: {}", id);

        Workflow workflow = getWorkflowById(id);
        workflowRepository.deleteById(id);

        auditService.logAction("WORKFLOW_DELETED", "Workflow", id.toString(),
            "Deleted workflow: " + workflow.getName());
    }
}
