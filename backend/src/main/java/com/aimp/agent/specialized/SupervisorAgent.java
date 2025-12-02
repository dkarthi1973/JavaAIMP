package com.aimp.agent.specialized;

import com.aimp.agent.core.*;
import com.aimp.agent.orchestration.AgentCommunicator;
import com.aimp.agent.orchestration.ModelContextManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Supervisor Agent - Orchestrates and delegates tasks to specialized worker agents
 * Implements Hierarchical Agent Teams pattern
 */
@Slf4j
@Component
public class SupervisorAgent extends BaseAgent {

    private final List<Agent> workerAgents;

    public SupervisorAgent(
        @Qualifier("llamaChatClient") ChatClient chatClient,
        AgentCommunicator communicator,
        ModelContextManager contextManager,
        PlanningAgent planningAgent,
        ExecutionAgent executionAgent,
        PlaybookGenerationAgent playbookGenerationAgent,
        ValidationAgent validationAgent,
        MonitoringAgent monitoringAgent
    ) {
        super(chatClient, communicator, contextManager);
        this.workerAgents = List.of(
            planningAgent,
            executionAgent,
            playbookGenerationAgent,
            validationAgent,
            monitoringAgent
        );
    }

    @Override
    public String getName() {
        return "SupervisorAgent";
    }

    @Override
    public AgentCapability getCapability() {
        return AgentCapability.ORCHESTRATION;
    }

    @Override
    public Mono<AgentResponse> execute(AgentRequest request) {
        logAction("Received task: " + request.getDescription());
        setStatus(AgentStatus.BUSY);

        return analyzeRequest(request)
            .flatMap(analysis -> createExecutionPlan(analysis, request))
            .flatMap(this::delegateToWorkers)
            .flatMap(results -> aggregateResults(request, results))
            .doOnSuccess(response -> setStatus(AgentStatus.IDLE))
            .doOnError(error -> {
                setStatus(AgentStatus.ERROR);
                logError("Supervisor execution failed", (Exception) error);
            });
    }

    /**
     * Analyze the incoming request to understand what needs to be done
     */
    private Mono<TaskAnalysis> analyzeRequest(AgentRequest request) {
        String prompt = String.format("""
            Analyze the following task and determine what needs to be done:

            Task: %s
            Parameters: %s

            Identify:
            1. The primary objective
            2. Required capabilities
            3. Complexity level
            4. Whether it needs multiple agents
            5. Recommended approach

            Provide a structured analysis.
            """,
            request.getDescription(),
            request.getParameters()
        );

        return think(prompt)
            .map(response -> parseTaskAnalysis(response, request));
    }

    /**
     * Create an execution plan based on task analysis
     */
    private Mono<ExecutionPlan> createExecutionPlan(TaskAnalysis analysis, AgentRequest request) {
        logAction("Creating execution plan for: " + analysis.getObjective());

        String prompt = String.format("""
            Create a detailed execution plan for this task:

            Objective: %s
            Complexity: %s
            Required Capabilities: %s

            Break down the task into steps and assign to appropriate agents:
            - PlanningAgent: For creating detailed plans and reasoning
            - PlaybookGenerationAgent: For generating automation playbooks
            - ValidationAgent: For validating playbooks and configurations
            - ExecutionAgent: For executing tasks and playbooks
            - MonitoringAgent: For tracking execution progress

            Provide a structured plan with agent assignments and dependencies.
            """,
            analysis.getObjective(),
            analysis.getComplexity(),
            analysis.getRequiredCapabilities()
        );

        return think(prompt)
            .map(response -> parseExecutionPlan(response, analysis, request));
    }

    /**
     * Delegate tasks to worker agents according to the execution plan
     */
    private Mono<List<AgentResponse>> delegateToWorkers(ExecutionPlan plan) {
        logAction("Delegating to " + plan.getSteps().size() + " worker agents");

        return Flux.fromIterable(plan.getSteps())
            .flatMap(step -> {
                Agent agent = findCapableAgent(step.getRequiredCapability());
                if (agent != null) {
                    logAction("Delegating to " + agent.getName() + ": " + step.getDescription());
                    return agent.execute(step.toAgentRequest())
                        .doOnSuccess(resp -> logAction(agent.getName() + " completed: " + resp.getMessage()));
                }
                return Mono.just(AgentResponse.error(
                    "No capable agent found",
                    "Required capability: " + step.getRequiredCapability()
                ));
            })
            .collectList();
    }

    /**
     * Aggregate results from all worker agents
     */
    private Mono<AgentResponse> aggregateResults(AgentRequest originalRequest, List<AgentResponse> results) {
        logAction("Aggregating results from " + results.size() + " agents");

        boolean allSuccess = results.stream().allMatch(AgentResponse::isSuccess);

        Map<String, Object> aggregatedData = new HashMap<>();
        aggregatedData.put("total_steps", results.size());
        aggregatedData.put("successful_steps", results.stream().filter(AgentResponse::isSuccess).count());
        aggregatedData.put("failed_steps", results.stream().filter(r -> !r.isSuccess()).count());
        aggregatedData.put("step_results", results);

        String message = allSuccess
            ? "All tasks completed successfully"
            : "Some tasks failed. Check step_results for details.";

        return Mono.just(AgentResponse.builder()
            .requestId(originalRequest.getId())
            .agentName(getName())
            .success(allSuccess)
            .message(message)
            .data(aggregatedData)
            .build());
    }

    /**
     * Find a worker agent with the required capability
     */
    private Agent findCapableAgent(AgentCapability capability) {
        return workerAgents.stream()
            .filter(agent -> agent.getCapability() == capability)
            .findFirst()
            .orElse(null);
    }

    /**
     * Parse task analysis from LLM response
     */
    private TaskAnalysis parseTaskAnalysis(String response, AgentRequest request) {
        // In production, use proper parsing (JSON or structured output)
        return TaskAnalysis.builder()
            .objective(request.getDescription())
            .complexity(determineComplexity(response))
            .requiredCapabilities(extractCapabilities(response))
            .multiAgentRequired(response.toLowerCase().contains("multiple") ||
                               response.toLowerCase().contains("several"))
            .recommendedApproach(response)
            .build();
    }

    /**
     * Parse execution plan from LLM response
     */
    private ExecutionPlan parseExecutionPlan(String response, TaskAnalysis analysis, AgentRequest request) {
        List<ExecutionStep> steps = new ArrayList<>();

        // Example: For playbook generation task
        if (response.toLowerCase().contains("playbook")) {
            steps.add(ExecutionStep.builder()
                .stepOrder(1)
                .description("Plan playbook structure")
                .requiredCapability(AgentCapability.PLANNING)
                .build());

            steps.add(ExecutionStep.builder()
                .stepOrder(2)
                .description("Generate playbook content")
                .requiredCapability(AgentCapability.PLAYBOOK_GENERATION)
                .build());

            steps.add(ExecutionStep.builder()
                .stepOrder(3)
                .description("Validate playbook")
                .requiredCapability(AgentCapability.VALIDATION)
                .build());
        }

        // Default: At least delegate to planning agent
        if (steps.isEmpty()) {
            steps.add(ExecutionStep.builder()
                .stepOrder(1)
                .description(analysis.getObjective())
                .requiredCapability(AgentCapability.PLANNING)
                .build());
        }

        return ExecutionPlan.builder()
            .planId(request.getId())
            .objective(analysis.getObjective())
            .steps(steps)
            .originalRequest(request)
            .build();
    }

    private String determineComplexity(String response) {
        if (response.toLowerCase().contains("complex") || response.toLowerCase().contains("multiple steps")) {
            return "HIGH";
        } else if (response.toLowerCase().contains("simple") || response.toLowerCase().contains("straightforward")) {
            return "LOW";
        }
        return "MEDIUM";
    }

    private List<String> extractCapabilities(String response) {
        List<String> capabilities = new ArrayList<>();
        for (AgentCapability cap : AgentCapability.values()) {
            if (response.toLowerCase().contains(cap.name().toLowerCase())) {
                capabilities.add(cap.name());
            }
        }
        return capabilities;
    }

    /**
     * Task Analysis data structure
     */
    @lombok.Data
    @lombok.Builder
    private static class TaskAnalysis {
        private String objective;
        private String complexity;
        private List<String> requiredCapabilities;
        private boolean multiAgentRequired;
        private String recommendedApproach;
    }

    /**
     * Execution Plan data structure
     */
    @lombok.Data
    @lombok.Builder
    private static class ExecutionPlan {
        private String planId;
        private String objective;
        private List<ExecutionStep> steps;
        private AgentRequest originalRequest;
    }

    /**
     * Execution Step data structure
     */
    @lombok.Data
    @lombok.Builder
    private static class ExecutionStep {
        private int stepOrder;
        private String description;
        private AgentCapability requiredCapability;
        private Map<String, Object> parameters;

        public AgentRequest toAgentRequest() {
            return AgentRequest.builder()
                .taskType("DELEGATED_TASK")
                .description(description)
                .requiredCapability(requiredCapability)
                .parameters(parameters != null ? parameters : new HashMap<>())
                .build();
        }
    }
}
