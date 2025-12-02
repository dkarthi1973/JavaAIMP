package com.aimp.api.controller;

import com.aimp.api.dto.ApiResponse;
import com.aimp.api.dto.ExecutionRequest;
import com.aimp.domain.model.ExecutionJob;
import com.aimp.service.ExecutionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * REST controller for execution management
 */
@Slf4j
@RestController
@RequestMapping("/api/executions")
@RequiredArgsConstructor
public class ExecutionController {

    private final ExecutionService executionService;

    /**
     * Get all executions
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('OPERATOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<ExecutionJob>>> getAllExecutions() {
        log.info("GET /executions - Get all executions");
        List<ExecutionJob> executions = executionService.getAllExecutions();
        return ResponseEntity.ok(ApiResponse.success(executions));
    }

    /**
     * Get execution by ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('OPERATOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<ExecutionJob>> getExecutionById(@PathVariable Long id) {
        log.info("GET /executions/{} - Get execution by ID", id);
        try {
            ExecutionJob execution = executionService.getExecutionById(id);
            return ResponseEntity.ok(ApiResponse.success(execution));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Execution not found", e.getMessage()));
        }
    }

    /**
     * Get active executions
     */
    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('OPERATOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<ExecutionJob>>> getActiveExecutions() {
        log.info("GET /executions/active - Get active executions");
        List<ExecutionJob> executions = executionService.getActiveExecutions();
        return ResponseEntity.ok(ApiResponse.success(executions));
    }

    /**
     * Execute playbook
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('OPERATOR', 'ADMIN')")
    public Mono<ResponseEntity<ApiResponse<ExecutionJob>>> executePlaybook(
        @Valid @RequestBody ExecutionRequest request
    ) {
        log.info("POST /executions - Execute playbook: {}", request.getPlaybookId());

        return executionService.executePlaybook(
                request.getPlaybookId(),
                request.getTargetServerIds(),
                request.getVariables()
            )
            .map(execution -> ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Execution started", execution)))
            .onErrorResume(error -> Mono.just(
                ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Execution failed", error.getMessage()))
            ));
    }

    /**
     * Cancel execution
     */
    @PostMapping("/{jobId}/cancel")
    @PreAuthorize("hasAnyRole('OPERATOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<ExecutionJob>> cancelExecution(@PathVariable String jobId) {
        log.info("POST /executions/{}/cancel - Cancel execution", jobId);
        try {
            ExecutionJob cancelled = executionService.cancelExecution(jobId);
            return ResponseEntity.ok(ApiResponse.success("Execution cancelled", cancelled));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Failed to cancel execution", e.getMessage()));
        }
    }

    /**
     * Retry failed execution
     */
    @PostMapping("/{jobId}/retry")
    @PreAuthorize("hasAnyRole('OPERATOR', 'ADMIN')")
    public Mono<ResponseEntity<ApiResponse<ExecutionJob>>> retryExecution(@PathVariable String jobId) {
        log.info("POST /executions/{}/retry - Retry execution", jobId);

        return executionService.retryExecution(jobId)
            .map(execution -> ResponseEntity.ok(
                ApiResponse.success("Execution retried", execution)))
            .onErrorResume(error -> Mono.just(
                ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to retry execution", error.getMessage()))
            ));
    }

    /**
     * Get execution health
     */
    @GetMapping("/{jobId}/health")
    @PreAuthorize("hasAnyRole('OPERATOR', 'ADMIN')")
    public Mono<ResponseEntity<ApiResponse<Map<String, Object>>>> getExecutionHealth(@PathVariable String jobId) {
        log.info("GET /executions/{}/health - Get execution health", jobId);

        return executionService.getExecutionHealth(jobId)
            .map(health -> ResponseEntity.ok(ApiResponse.success(health)))
            .onErrorResume(error -> Mono.just(
                ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Health check failed", error.getMessage()))
            ));
    }

    /**
     * Get execution statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('OPERATOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStatistics() {
        log.info("GET /executions/statistics - Get execution statistics");
        Map<String, Object> stats = executionService.getExecutionStatistics();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
