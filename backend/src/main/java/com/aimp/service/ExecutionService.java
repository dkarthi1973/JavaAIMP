package com.aimp.service;

import com.aimp.agent.core.AgentRequest;
import com.aimp.agent.specialized.ExecutionAgent;
import com.aimp.agent.specialized.MonitoringAgent;
import com.aimp.domain.model.ExecutionJob;
import com.aimp.domain.model.Playbook;
import com.aimp.domain.repository.ExecutionJobRepository;
import com.aimp.domain.repository.PlaybookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service for managing playbook and workflow executions
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExecutionService {

    private final ExecutionJobRepository executionJobRepository;
    private final PlaybookRepository playbookRepository;
    private final ExecutionAgent executionAgent;
    private final MonitoringAgent monitoringAgent;
    private final AuditService auditService;

    /**
     * Execute a playbook
     */
    @Transactional
    public Mono<ExecutionJob> executePlaybook(Long playbookId, List<Long> targetServerIds, Map<String, Object> variables) {
        log.info("Executing playbook: {} on servers: {}", playbookId, targetServerIds);

        Playbook playbook = playbookRepository.findById(playbookId)
            .orElseThrow(() -> new RuntimeException("Playbook not found: " + playbookId));

        // Create execution job
        String jobId = UUID.randomUUID().toString();
        ExecutionJob job = ExecutionJob.builder()
            .jobId(jobId)
            .executionType(ExecutionJob.ExecutionType.PLAYBOOK)
            .playbook(playbook)
            .targetServers(targetServerIds.toString())
            .status(ExecutionJob.ExecutionStatus.PENDING)
            .initiatedBy(getCurrentUserId())
            .approvalStatus(ExecutionJob.ApprovalStatus.NOT_REQUIRED)
            .variables(variables != null ? variables.toString() : null)
            .build();

        ExecutionJob savedJob = executionJobRepository.save(job);
        auditService.logAction("EXECUTION_CREATED", "ExecutionJob", jobId,
            "Created execution for playbook: " + playbook.getName());

        // Start monitoring
        startMonitoring(jobId);

        // Execute using agent
        return performExecution(savedJob, playbook);
    }

    /**
     * Perform the actual execution
     */
    private Mono<ExecutionJob> performExecution(ExecutionJob job, Playbook playbook) {
        // Create agent request
        AgentRequest request = AgentRequest.builder()
            .taskType("EXECUTE_PLAYBOOK")
            .description("Execute playbook: " + playbook.getName())
            .build();

        request.addParameter("playbook_content", playbook.getContent());
        request.addParameter("playbook_type", playbook.getPlaybookType().name());
        request.addParameter("target_servers", job.getTargetServers());
        request.addParameter("execution_id", job.getJobId());

        // Update job status
        job.setStatus(ExecutionJob.ExecutionStatus.RUNNING);
        job.setStartTime(Instant.now());
        executionJobRepository.save(job);

        return executionAgent.execute(request)
            .map(response -> {
                // Update job with results
                if (response.isSuccess()) {
                    job.setStatus(ExecutionJob.ExecutionStatus.SUCCESS);
                    auditService.logAction("EXECUTION_SUCCESS", "ExecutionJob", job.getJobId(),
                        "Execution completed successfully");
                } else {
                    job.setStatus(ExecutionJob.ExecutionStatus.FAILED);
                    auditService.logFailure("EXECUTION_FAILED", "ExecutionJob", job.getJobId(),
                        response.getError());
                }

                job.setEndTime(Instant.now());
                job.calculateDuration();

                // Stop monitoring
                stopMonitoring(job.getJobId());

                return executionJobRepository.save(job);
            })
            .onErrorResume(error -> {
                log.error("Execution failed", error);
                job.setStatus(ExecutionJob.ExecutionStatus.FAILED);
                job.setEndTime(Instant.now());
                job.calculateDuration();

                auditService.logFailure("EXECUTION_ERROR", "ExecutionJob", job.getJobId(),
                    error.getMessage());

                stopMonitoring(job.getJobId());

                return Mono.just(executionJobRepository.save(job));
            });
    }

    /**
     * Get execution job by ID
     */
    public ExecutionJob getExecutionById(Long id) {
        log.debug("Fetching execution by id: {}", id);
        return executionJobRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Execution not found: " + id));
    }

    /**
     * Get execution job by job ID
     */
    public ExecutionJob getExecutionByJobId(String jobId) {
        log.debug("Fetching execution by job id: {}", jobId);
        return executionJobRepository.findByJobId(jobId)
            .orElseThrow(() -> new RuntimeException("Execution not found: " + jobId));
    }

    /**
     * Get all executions
     */
    public List<ExecutionJob> getAllExecutions() {
        log.debug("Fetching all executions");
        return executionJobRepository.findAll();
    }

    /**
     * Get active executions
     */
    public List<ExecutionJob> getActiveExecutions() {
        log.debug("Fetching active executions");
        return executionJobRepository.findActiveExecutions();
    }

    /**
     * Get executions by status
     */
    public List<ExecutionJob> getExecutionsByStatus(ExecutionJob.ExecutionStatus status) {
        log.debug("Fetching executions by status: {}", status);
        return executionJobRepository.findByStatus(status);
    }

    /**
     * Get executions by user
     */
    public List<ExecutionJob> getExecutionsByUser(String userId) {
        log.debug("Fetching executions by user: {}", userId);
        return executionJobRepository.findByInitiatedBy(userId);
    }

    /**
     * Get executions by date range
     */
    public List<ExecutionJob> getExecutionsByDateRange(Instant startDate, Instant endDate) {
        log.debug("Fetching executions from {} to {}", startDate, endDate);
        return executionJobRepository.findByDateRange(startDate, endDate);
    }

    /**
     * Get executions for a playbook
     */
    public List<ExecutionJob> getExecutionsForPlaybook(Long playbookId) {
        log.debug("Fetching executions for playbook: {}", playbookId);
        return executionJobRepository.findByPlaybookId(playbookId);
    }

    /**
     * Cancel execution
     */
    @Transactional
    public ExecutionJob cancelExecution(String jobId) {
        log.info("Cancelling execution: {}", jobId);

        ExecutionJob job = getExecutionByJobId(jobId);

        if (job.getStatus() != ExecutionJob.ExecutionStatus.RUNNING &&
            job.getStatus() != ExecutionJob.ExecutionStatus.PENDING) {
            throw new RuntimeException("Cannot cancel execution in status: " + job.getStatus());
        }

        job.setStatus(ExecutionJob.ExecutionStatus.CANCELLED);
        job.setEndTime(Instant.now());
        job.calculateDuration();

        ExecutionJob saved = executionJobRepository.save(job);
        auditService.logAction("EXECUTION_CANCELLED", "ExecutionJob", jobId,
            "Execution cancelled by user");

        stopMonitoring(jobId);

        return saved;
    }

    /**
     * Retry failed execution
     */
    @Transactional
    public Mono<ExecutionJob> retryExecution(String jobId) {
        log.info("Retrying execution: {}", jobId);

        ExecutionJob originalJob = getExecutionByJobId(jobId);

        if (originalJob.getStatus() != ExecutionJob.ExecutionStatus.FAILED) {
            return Mono.error(new RuntimeException("Can only retry failed executions"));
        }

        // Create new execution job
        String newJobId = UUID.randomUUID().toString();
        ExecutionJob newJob = ExecutionJob.builder()
            .jobId(newJobId)
            .executionType(originalJob.getExecutionType())
            .playbook(originalJob.getPlaybook())
            .targetServers(originalJob.getTargetServers())
            .status(ExecutionJob.ExecutionStatus.PENDING)
            .initiatedBy(getCurrentUserId())
            .approvalStatus(ExecutionJob.ApprovalStatus.NOT_REQUIRED)
            .variables(originalJob.getVariables())
            .build();

        ExecutionJob saved = executionJobRepository.save(newJob);
        auditService.logAction("EXECUTION_RETRIED", "ExecutionJob", newJobId,
            "Retrying failed execution: " + jobId);

        // Start monitoring
        startMonitoring(newJobId);

        // Execute
        return performExecution(saved, originalJob.getPlaybook());
    }

    /**
     * Get execution statistics
     */
    public Map<String, Object> getExecutionStatistics() {
        log.debug("Calculating execution statistics");

        long total = executionJobRepository.count();
        long success = executionJobRepository.countByStatus(ExecutionJob.ExecutionStatus.SUCCESS);
        long failed = executionJobRepository.countByStatus(ExecutionJob.ExecutionStatus.FAILED);
        long running = executionJobRepository.countByStatus(ExecutionJob.ExecutionStatus.RUNNING);
        long pending = executionJobRepository.countByStatus(ExecutionJob.ExecutionStatus.PENDING);

        Map<String, Object> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("success", success);
        stats.put("failed", failed);
        stats.put("running", running);
        stats.put("pending", pending);
        stats.put("success_rate", total > 0 ? (double) success / total * 100 : 0);
        stats.put("failure_rate", total > 0 ? (double) failed / total * 100 : 0);

        return stats;
    }

    /**
     * Start monitoring for execution
     */
    private void startMonitoring(String executionId) {
        AgentRequest monitorRequest = AgentRequest.builder()
            .taskType("START_MONITORING")
            .description("Monitor execution: " + executionId)
            .build();

        monitorRequest.addParameter("action", "START");
        monitorRequest.addParameter("execution_id", executionId);

        monitoringAgent.execute(monitorRequest).subscribe(
            response -> log.debug("Monitoring started for execution: {}", executionId),
            error -> log.error("Failed to start monitoring", error)
        );
    }

    /**
     * Stop monitoring for execution
     */
    private void stopMonitoring(String executionId) {
        AgentRequest monitorRequest = AgentRequest.builder()
            .taskType("STOP_MONITORING")
            .description("Stop monitoring: " + executionId)
            .build();

        monitorRequest.addParameter("action", "STOP");
        monitorRequest.addParameter("execution_id", executionId);

        monitoringAgent.execute(monitorRequest).subscribe(
            response -> log.debug("Monitoring stopped for execution: {}", executionId),
            error -> log.error("Failed to stop monitoring", error)
        );
    }

    /**
     * Get execution health
     */
    public Mono<Map<String, Object>> getExecutionHealth(String jobId) {
        log.debug("Getting execution health for: {}", jobId);

        AgentRequest request = AgentRequest.builder()
            .taskType("CHECK_HEALTH")
            .description("Check health for: " + jobId)
            .build();

        request.addParameter("action", "CHECK");
        request.addParameter("execution_id", jobId);

        return monitoringAgent.execute(request)
            .map(response -> response.getData());
    }

    /**
     * Get current user ID
     */
    private String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return "SYSTEM";
    }
}
