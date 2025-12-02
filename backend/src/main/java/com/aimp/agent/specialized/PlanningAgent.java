package com.aimp.agent.specialized;

import com.aimp.agent.core.*;
import com.aimp.agent.orchestration.AgentCommunicator;
import com.aimp.agent.orchestration.ModelContextManager;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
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
 * Planning Agent - Creates detailed execution plans using ReAct (Reason + Act) pattern
 * Breaks down complex goals into executable steps
 */
@Slf4j
@Component
public class PlanningAgent extends BaseAgent {

    private static final int MAX_REASONING_ITERATIONS = 5;

    public PlanningAgent(
        @Qualifier("llamaChatClient") ChatClient chatClient,
        AgentCommunicator communicator,
        ModelContextManager contextManager
    ) {
        super(chatClient, communicator, contextManager);
    }

    @Override
    public String getName() {
        return "PlanningAgent";
    }

    @Override
    public AgentCapability getCapability() {
        return AgentCapability.PLANNING;
    }

    @Override
    public Mono<AgentResponse> execute(AgentRequest request) {
        logAction("Starting planning for: " + request.getDescription());
        setStatus(AgentStatus.BUSY);

        return analyzeGoal(request)
            .flatMap(goal -> reactLoop(goal, request))
            .flatMap(this::validatePlan)
            .map(plan -> createSuccessResponse(request, plan))
            .doOnSuccess(response -> setStatus(AgentStatus.IDLE))
            .onErrorResume(error -> {
                setStatus(AgentStatus.ERROR);
                logError("Planning failed", (Exception) error);
                return Mono.just(AgentResponse.error(
                    "Planning failed: " + error.getMessage(),
                    error.toString()
                ));
            });
    }

    /**
     * Analyze the goal to understand what needs to be accomplished
     */
    private Mono<Goal> analyzeGoal(AgentRequest request) {
        String prompt = String.format("""
            Analyze this goal and provide a clear understanding:

            Goal: %s
            Context: %s

            Provide:
            1. Clear objective statement
            2. Key requirements
            3. Constraints and considerations
            4. Success criteria
            5. Potential challenges
            """,
            request.getDescription(),
            request.getParameters()
        );

        return think(prompt)
            .map(response -> Goal.builder()
                .description(request.getDescription())
                .objective(extractObjective(response))
                .requirements(extractRequirements(response))
                .constraints(extractConstraints(response))
                .successCriteria(extractSuccessCriteria(response))
                .context(request.getParameters())
                .build());
    }

    /**
     * ReAct Loop: Reason + Act iteratively until plan is complete
     * This implements the ReAct pattern for multi-step reasoning
     */
    private Mono<ExecutionPlan> reactLoop(Goal goal, AgentRequest request) {
        return Mono.defer(() -> {
            List<ReasoningStep> reasoningHistory = new ArrayList<>();
            List<PlanStep> planSteps = new ArrayList<>();

            return reactIteration(goal, reasoningHistory, planSteps, 0)
                .map(steps -> ExecutionPlan.builder()
                    .planId(request.getId())
                    .goal(goal.getDescription())
                    .steps(steps)
                    .reasoningHistory(reasoningHistory)
                    .build());
        });
    }

    /**
     * Single iteration of ReAct pattern: Thought → Action → Observation
     */
    private Mono<List<PlanStep>> reactIteration(
        Goal goal,
        List<ReasoningStep> history,
        List<PlanStep> currentSteps,
        int iteration
    ) {
        if (iteration >= MAX_REASONING_ITERATIONS || isPlanComplete(currentSteps, goal)) {
            return Mono.just(currentSteps);
        }

        // Thought: Reason about what to do next
        return reason(goal, history, currentSteps)
            .flatMap(thought -> {
                history.add(ReasoningStep.thought(thought));

                // Action: Decide on the next step
                return act(thought, goal, currentSteps)
                    .flatMap(action -> {
                        history.add(ReasoningStep.action(action.getDescription()));
                        currentSteps.add(action);

                        // Observation: Evaluate the action
                        return observe(action, goal, currentSteps)
                            .flatMap(observation -> {
                                history.add(ReasoningStep.observation(observation));

                                // Continue iteration
                                return reactIteration(goal, history, currentSteps, iteration + 1);
                            });
                    });
            });
    }

    /**
     * Thought: Reason about the current state and next steps
     */
    private Mono<String> reason(Goal goal, List<ReasoningStep> history, List<PlanStep> currentSteps) {
        String prompt = String.format("""
            Goal: %s
            Objective: %s

            Current plan has %d steps:
            %s

            Reasoning history:
            %s

            Think about:
            1. What has been planned so far?
            2. What still needs to be done?
            3. What should be the next step?
            4. Are there any dependencies or prerequisites?

            Provide your reasoning.
            """,
            goal.getDescription(),
            goal.getObjective(),
            currentSteps.size(),
            formatSteps(currentSteps),
            formatHistory(history)
        );

        return think(prompt);
    }

    /**
     * Action: Determine the next concrete step based on reasoning
     */
    private Mono<PlanStep> act(String thought, Goal goal, List<PlanStep> currentSteps) {
        String prompt = String.format("""
            Based on this reasoning:
            %s

            Goal: %s

            Current steps: %d

            Determine the next specific action step.
            Provide:
            1. Step name
            2. Detailed description
            3. Type (playbook, validation, execution, etc.)
            4. Prerequisites
            5. Expected outcome
            """,
            thought,
            goal.getDescription(),
            currentSteps.size()
        );

        return think(prompt)
            .map(response -> PlanStep.builder()
                .stepNumber(currentSteps.size() + 1)
                .name(extractStepName(response))
                .description(extractStepDescription(response))
                .type(extractStepType(response))
                .prerequisites(extractPrerequisites(response))
                .expectedOutcome(extractExpectedOutcome(response))
                .build());
    }

    /**
     * Observation: Evaluate the action and its impact on the plan
     */
    private Mono<String> observe(PlanStep action, Goal goal, List<PlanStep> currentSteps) {
        String prompt = String.format("""
            You just planned this step:
            Step %d: %s
            Description: %s

            Overall goal: %s

            Observe:
            1. Does this step align with the goal?
            2. Are there any issues or concerns?
            3. Is the plan complete now, or are more steps needed?
            4. What should happen next?

            Provide your observation.
            """,
            action.getStepNumber(),
            action.getName(),
            action.getDescription(),
            goal.getDescription()
        );

        return think(prompt);
    }

    /**
     * Check if the plan is complete
     */
    private boolean isPlanComplete(List<PlanStep> steps, Goal goal) {
        if (steps.isEmpty()) {
            return false;
        }

        // Check if we have enough steps (at least 3 for a meaningful plan)
        if (steps.size() < 3) {
            return false;
        }

        // In production, use LLM to verify completeness
        return steps.size() >= 5; // Temporary heuristic
    }

    /**
     * Validate the complete plan
     */
    private Mono<ExecutionPlan> validatePlan(ExecutionPlan plan) {
        logAction("Validating plan with " + plan.getSteps().size() + " steps");

        String prompt = String.format("""
            Validate this execution plan:

            Goal: %s

            Steps:
            %s

            Check:
            1. Are all steps necessary?
            2. Is the sequence logical?
            3. Are dependencies clear?
            4. Is anything missing?
            5. Can this plan achieve the goal?

            Provide validation feedback.
            """,
            plan.getGoal(),
            formatPlanSteps(plan.getSteps())
        );

        return think(prompt)
            .map(validation -> {
                plan.setValidationResult(validation);
                plan.setValid(validation.toLowerCase().contains("valid") ||
                             validation.toLowerCase().contains("good"));
                return plan;
            });
    }

    /**
     * Create success response with the plan
     */
    private AgentResponse createSuccessResponse(AgentRequest request, ExecutionPlan plan) {
        Map<String, Object> data = new HashMap<>();
        data.put("plan", plan);
        data.put("total_steps", plan.getSteps().size());
        data.put("valid", plan.isValid());
        data.put("reasoning_iterations", plan.getReasoningHistory().size() / 3); // Each iteration has 3 steps

        return AgentResponse.builder()
            .requestId(request.getId())
            .agentName(getName())
            .success(true)
            .message("Plan created with " + plan.getSteps().size() + " steps")
            .data(data)
            .build();
    }

    // Helper methods for extraction (in production, use structured output parsing)
    private String extractObjective(String response) {
        return response.lines()
            .filter(line -> line.toLowerCase().contains("objective"))
            .findFirst()
            .orElse(response.substring(0, Math.min(100, response.length())));
    }

    private List<String> extractRequirements(String response) {
        List<String> requirements = new ArrayList<>();
        response.lines()
            .filter(line -> line.toLowerCase().contains("requirement"))
            .forEach(requirements::add);
        return requirements;
    }

    private List<String> extractConstraints(String response) {
        List<String> constraints = new ArrayList<>();
        response.lines()
            .filter(line -> line.toLowerCase().contains("constraint"))
            .forEach(constraints::add);
        return constraints;
    }

    private List<String> extractSuccessCriteria(String response) {
        List<String> criteria = new ArrayList<>();
        response.lines()
            .filter(line -> line.toLowerCase().contains("success") ||
                          line.toLowerCase().contains("criteria"))
            .forEach(criteria::add);
        return criteria;
    }

    private String extractStepName(String response) {
        return response.lines()
            .filter(line -> line.toLowerCase().contains("name") ||
                          line.toLowerCase().contains("step"))
            .findFirst()
            .orElse("Step " + System.currentTimeMillis());
    }

    private String extractStepDescription(String response) {
        return response.lines()
            .filter(line -> line.toLowerCase().contains("description"))
            .findFirst()
            .orElse(response.substring(0, Math.min(200, response.length())));
    }

    private String extractStepType(String response) {
        if (response.toLowerCase().contains("playbook")) return "PLAYBOOK";
        if (response.toLowerCase().contains("validation")) return "VALIDATION";
        if (response.toLowerCase().contains("execution")) return "EXECUTION";
        return "GENERAL";
    }

    private List<String> extractPrerequisites(String response) {
        List<String> prereqs = new ArrayList<>();
        response.lines()
            .filter(line -> line.toLowerCase().contains("prerequisite") ||
                          line.toLowerCase().contains("dependency"))
            .forEach(prereqs::add);
        return prereqs;
    }

    private String extractExpectedOutcome(String response) {
        return response.lines()
            .filter(line -> line.toLowerCase().contains("outcome") ||
                          line.toLowerCase().contains("result"))
            .findFirst()
            .orElse("Step completed successfully");
    }

    private String formatSteps(List<PlanStep> steps) {
        if (steps.isEmpty()) return "No steps yet";
        StringBuilder sb = new StringBuilder();
        for (PlanStep step : steps) {
            sb.append(String.format("%d. %s: %s\n", step.getStepNumber(), step.getName(), step.getDescription()));
        }
        return sb.toString();
    }

    private String formatHistory(List<ReasoningStep> history) {
        if (history.isEmpty()) return "No history yet";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < history.size(); i++) {
            sb.append(String.format("%d. [%s] %s\n", i + 1, history.get(i).getType(), history.get(i).getContent()));
        }
        return sb.toString();
    }

    private String formatPlanSteps(List<PlanStep> steps) {
        StringBuilder sb = new StringBuilder();
        for (PlanStep step : steps) {
            sb.append(String.format("""
                Step %d: %s
                Type: %s
                Description: %s
                Prerequisites: %s
                Expected Outcome: %s

                """,
                step.getStepNumber(),
                step.getName(),
                step.getType(),
                step.getDescription(),
                step.getPrerequisites(),
                step.getExpectedOutcome()
            ));
        }
        return sb.toString();
    }

    // Data structures
    @Data
    @Builder
    private static class Goal {
        private String description;
        private String objective;
        private List<String> requirements;
        private List<String> constraints;
        private List<String> successCriteria;
        private Map<String, Object> context;
    }

    @Data
    @Builder
    private static class ExecutionPlan {
        private String planId;
        private String goal;
        private List<PlanStep> steps;
        private List<ReasoningStep> reasoningHistory;
        private String validationResult;
        private boolean valid;
    }

    @Data
    @Builder
    private static class PlanStep {
        private int stepNumber;
        private String name;
        private String description;
        private String type;
        private List<String> prerequisites;
        private String expectedOutcome;
    }

    @Data
    @AllArgsConstructor
    private static class ReasoningStep {
        private String type; // THOUGHT, ACTION, OBSERVATION
        private String content;

        static ReasoningStep thought(String content) {
            return new ReasoningStep("THOUGHT", content);
        }

        static ReasoningStep action(String content) {
            return new ReasoningStep("ACTION", content);
        }

        static ReasoningStep observation(String content) {
            return new ReasoningStep("OBSERVATION", content);
        }
    }
}
