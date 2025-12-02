package com.aimp.domain.repository;

import com.aimp.domain.model.Workflow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for Workflow entity
 */
@Repository
public interface WorkflowRepository extends JpaRepository<Workflow, Long> {

    Optional<Workflow> findByNameAndVersion(String name, String version);

    List<Workflow> findByStatus(Workflow.WorkflowStatus status);

    List<Workflow> findByWorkflowType(Workflow.WorkflowType workflowType);

    @Query("SELECT w FROM Workflow w WHERE w.status = 'ACTIVE'")
    List<Workflow> findActiveWorkflows();

    @Query("SELECT w FROM Workflow w WHERE w.name LIKE %:name%")
    List<Workflow> findByNameContaining(@Param("name") String name);
}
