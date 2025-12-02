package com.aimp.agent.specialized;

import com.aimp.agent.core.*;
import com.aimp.agent.orchestration.AgentCommunicator;
import com.aimp.agent.orchestration.ModelContextManager;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Execution Agent - Executes playbooks and tasks
 * Coordinates with execution engine for Ansible/Terraform/PowerShell
 */
@Slf4j
@Component
public class ExecutionAgent extends BaseAgent {

    public ExecutionAgent(
        @Qualifier("llamaChatClient") ChatClient chatClient,
        AgentCommunicator communicator,
        ModelContextManager contextManager
    ) {
        super(chatClient, communicator, contextManager);
    }

    @Override
    public String getName() {
        return "ExecutionAgent";
    }

    @Override
    public AgentCapability getCapability() {
        return AgentCapability.EXECUTION;
    }

    @Override
    public Mono<AgentResponse> execute(AgentRequest request) {
        logAction("Executing task: " + request.getDescription());
        setStatus(AgentStatus.BUSY);

        return parseExecutionRequest(request)
            .flatMap(this::validateExecution)
            .flatMap(this::prepareExecution)
            .flatMap(this::performExecution)
            .flatMap(this::verifyExecution)
            .map(result -> createSuccessResponse(request, result))
            .doOnSuccess(response -> setStatus(AgentStatus.IDLE))
            .onErrorResume(error -> {
                setStatus(AgentStatus.ERROR);
                logError("Execution failed", (Exception) error);
                return Mono.just(AgentResponse.error(
                    "Execution failed: " + error.getMessage(),
                    error.toString()
                ));
            });
    }

    /**
     * Parse execution request to understand what needs to be executed
     */
    private Mono<ExecutionContext> parseExecutionRequest(AgentRequest request) {
        String playbookContent = request.getParameter("playbook_content", String.class);
        String playbookType = request.getParameter("playbook_type", String.class);
        String targetServers = request.getParameter("target_servers", String.class);

        return Mono.just(ExecutionContext.builder()
            .executionId(UUID.randomUUID().toString())
            .playbookContent(playbookContent != null ? playbookContent : "# Auto-generated")
            .playbookType(playbookType != null ? playbookType : "ANSIBLE")
            .targetServers(targetServers != null ? targetServers : "localhost")
            .description(request.getDescription())
            .parameters(request.getParameters())
            .startTime(Instant.now())
            .build());
    }

    /**
     * Validate execution prerequisites
     */
    private Mono<ExecutionContext> validateExecution(ExecutionContext context) {
        logAction("Validating execution prerequisites");

        String prompt = String.format("""
            Validate this execution request:

            Playbook Type: %s
            Target Servers: %s
            Description: %s

            Check:
            1. Is the playbook type valid?
            2. Are target servers specified?
            3. Are there any safety concerns?
            4. What are the risks?
            5. Should this require approval?

            Provide validation result.
            """,
            context.getPlaybookType(),
            context.getTargetServers(),
            context.getDescription()
        );

        return think(prompt)
            .map(validation -> {
                context.setValidationResult(validation);
                context.setValid(!validation.toLowerCase().contains("invalid") &&
                               !validation.toLowerCase().contains("error"));
                return context;
            });
    }

    /**
     * Prepare for execution
     */
    private Mono<ExecutionContext> prepareExecution(ExecutionContext context) {
        if (!context.isValid()) {
            return Mono.error(new RuntimeException("Validation failed: " + context.getValidationResult()));
        }

        logAction("Preparing execution environment");

        // In production, this would:
        // 1. Write playbook to temp file
        // 2. Generate inventory file
        // 3. Prepare SSH connections
        // 4. Set up logging

        context.setPrepared(true);
        return Mono.just(context);
    }

    /**
     * Perform the actual execution
     */
    private Mono<ExecutionResult> performExecution(ExecutionContext context) {
        logAction("Executing " + context.getPlaybookType() + " on " + context.getTargetServers());

        // Simulate execution (in production, this would call actual execution engine)
        return Mono.fromCallable(() -> {
            try {
                // Simulate some work
                Thread.sleep(1000);

                return ExecutionResult.builder()
                    .executionId(context.getExecutionId())
                    .status("SUCCESS")
                    .output(generateMockOutput(context))
                    .error(null)
                    .returnCode(0)
                    .startTime(context.getStartTime())
                    .endTime(Instant.now())
                    .durationMs(1000L)
                    .build();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Execution interrupted", e);
            }
        });
    }

    /**
     * Verify execution results
     */
    private Mono<ExecutionResult> verifyExecution(ExecutionResult result) {
        logAction("Verifying execution results");

        String prompt = String.format("""
            Verify this execution result:

            Status: %s
            Return Code: %d
            Output:
            %s

            Error:
            %s

            Determine:
            1. Did the execution succeed?
            2. Are there any warnings?
            3. Is post-verification needed?
            4. What was accomplished?

            Provide verification analysis.
            """,
            result.getStatus(),
            result.getReturnCode(),
            result.getOutput(),
            result.getError()
        );

        return think(prompt)
            .map(verification -> {
                result.setVerification(verification);
                result.setVerified(verification.toLowerCase().contains("success") ||
                                 verification.toLowerCase().contains("accomplished"));
                return result;
            });
    }

    /**
     * Create success response
     */
    private AgentResponse createSuccessResponse(AgentRequest request, ExecutionResult result) {
        Map<String, Object> data = new HashMap<>();
        data.put("execution_id", result.getExecutionId());
        data.put("status", result.getStatus());
        data.put("return_code", result.getReturnCode());
        data.put("duration_ms", result.getDurationMs());
        data.put("output", result.getOutput());
        data.put("verified", result.isVerified());

        return AgentResponse.builder()
            .requestId(request.getId())
            .agentName(getName())
            .success(result.getReturnCode() == 0)
            .message("Execution completed with status: " + result.getStatus())
            .data(data)
            .executionTimeMs(result.getDurationMs())
            .build();
    }

    /**
     * Generate mock output for demonstration
     */
    private String generateMockOutput(ExecutionContext context) {
        return String.format("""
            PLAY [Execute %s] **************************************************

            TASK [Gathering Facts] *********************************************
            ok: [%s]

            TASK [Main Task] ***************************************************
            changed: [%s]

            PLAY RECAP *********************************************************
            %s : ok=2 changed=1 unreachable=0 failed=0 skipped=0 rescued=0 ignored=0
            """,
            context.getDescription(),
            context.getTargetServers(),
            context.getTargetServers(),
            context.getTargetServers()
        );
    }

    // Data structures
    @Data
    @Builder
    private static class ExecutionContext {
        private String executionId;
        private String playbookContent;
        private String playbookType;
        private String targetServers;
        private String description;
        private Map<String, Object> parameters;
        private Instant startTime;
        private String validationResult;
        private boolean valid;
        private boolean prepared;
    }

    @Data
    @Builder
    private static class ExecutionResult {
        private String executionId;
        private String status;
        private String output;
        private String error;
        private int returnCode;
        private Instant startTime;
        private Instant endTime;
        private Long durationMs;
        private String verification;
        private boolean verified;
    }
}
