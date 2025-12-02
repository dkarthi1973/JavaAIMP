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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Validation Agent - Validates playbooks and configurations using CRAG with Self-Reflection
 * CRAG = Corrective Retrieval-Augmented Generation
 *
 * Process: Generate → Self-Assess → Correct → Re-validate → Execute
 */
@Slf4j
@Component
public class ValidationAgent extends BaseAgent {

    private static final int MAX_CORRECTION_ITERATIONS = 3;

    public ValidationAgent(
        @Qualifier("llamaChatClient") ChatClient chatClient,
        AgentCommunicator communicator,
        ModelContextManager contextManager
    ) {
        super(chatClient, communicator, contextManager);
    }

    @Override
    public String getName() {
        return "ValidationAgent";
    }

    @Override
    public AgentCapability getCapability() {
        return AgentCapability.VALIDATION;
    }

    @Override
    public Mono<AgentResponse> execute(AgentRequest request) {
        logAction("Validating: " + request.getDescription());
        setStatus(AgentStatus.BUSY);

        return parseValidationRequest(request)
            .flatMap(this::performValidation)
            .flatMap(this::selfReflect)  // CRAG: Self-assessment
            .flatMap(this::correctIfNeeded)  // CRAG: Correction loop
            .map(result -> createSuccessResponse(request, result))
            .doOnSuccess(response -> setStatus(AgentStatus.IDLE))
            .onErrorResume(error -> {
                setStatus(AgentStatus.ERROR);
                logError("Validation failed", (Exception) error);
                return Mono.just(AgentResponse.error(
                    "Validation failed: " + error.getMessage(),
                    error.toString()
                ));
            });
    }

    /**
     * Parse validation request
     */
    private Mono<ValidationContext> parseValidationRequest(AgentRequest request) {
        String content = request.getParameter("content", String.class);
        String type = request.getParameter("type", String.class);

        return Mono.just(ValidationContext.builder()
            .originalContent(content != null ? content : request.getDescription())
            .contentType(type != null ? type : "PLAYBOOK")
            .correctedContent(content)
            .issues(new ArrayList<>())
            .correctionHistory(new ArrayList<>())
            .build());
    }

    /**
     * Perform initial validation checks
     */
    private Mono<ValidationContext> performValidation(ValidationContext context) {
        logAction("Performing " + context.getContentType() + " validation");

        String prompt = String.format("""
            Validate this %s:

            Content:
            %s

            Perform comprehensive validation:
            1. Syntax validation
            2. Security checks (hardcoded credentials, unsafe commands)
            3. Best practices compliance
            4. Logic errors
            5. Performance concerns
            6. Missing components

            For each issue found, provide:
            - Severity (CRITICAL, HIGH, MEDIUM, LOW)
            - Description
            - Location (line number if applicable)
            - Recommendation for fix

            Format as structured output.
            """,
            context.getContentType(),
            context.getOriginalContent()
        );

        return think(prompt)
            .map(validationResult -> {
                List<ValidationIssue> issues = parseIssues(validationResult);
                context.setIssues(issues);
                context.setValidationResult(validationResult);
                context.setValid(issues.stream().noneMatch(i ->
                    i.getSeverity().equals("CRITICAL") || i.getSeverity().equals("HIGH")));
                return context;
            });
    }

    /**
     * Self-reflect on the validation results (CRAG - Self-Assessment)
     */
    private Mono<ValidationContext> selfReflect(ValidationContext context) {
        logAction("Performing self-reflection on validation results");

        String prompt = String.format("""
            Reflect on this validation analysis:

            Original Content:
            %s

            Validation Result:
            %s

            Issues Found: %d
            Valid: %s

            Self-Assessment Questions:
            1. Did I miss any important issues?
            2. Are my severity ratings accurate?
            3. Are there any false positives?
            4. Can all identified issues be automatically corrected?
            5. What is my confidence level in this validation?

            Provide honest self-assessment.
            """,
            context.getOriginalContent(),
            context.getValidationResult(),
            context.getIssues().size(),
            context.isValid()
        );

        return think(prompt)
            .map(reflection -> {
                context.setSelfReflection(reflection);
                context.setConfidence(extractConfidence(reflection));
                context.setNeedsCorrection(reflection.toLowerCase().contains("correct") ||
                                          reflection.toLowerCase().contains("fix") ||
                                          !context.isValid());
                return context;
            });
    }

    /**
     * Correct issues if needed (CRAG - Correction Loop)
     */
    private Mono<ValidationContext> correctIfNeeded(ValidationContext context) {
        if (!context.isNeedsCorrection() || context.isValid()) {
            logAction("No corrections needed");
            return Mono.just(context);
        }

        logAction("Starting correction loop");
        return correctionLoop(context, 0);
    }

    /**
     * Iterative correction loop
     */
    private Mono<ValidationContext> correctionLoop(ValidationContext context, int iteration) {
        if (iteration >= MAX_CORRECTION_ITERATIONS) {
            logAction("Max correction iterations reached");
            return Mono.just(context);
        }

        if (context.isValid() && !context.isNeedsCorrection()) {
            logAction("Content is now valid after " + iteration + " corrections");
            return Mono.just(context);
        }

        return generateCorrection(context, iteration)
            .flatMap(this::validateCorrection)
            .flatMap(this::reflectOnCorrection)
            .flatMap(correctedContext -> {
                if (correctedContext.isValid() || iteration >= MAX_CORRECTION_ITERATIONS - 1) {
                    return Mono.just(correctedContext);
                }
                return correctionLoop(correctedContext, iteration + 1);
            });
    }

    /**
     * Generate corrected version
     */
    private Mono<ValidationContext> generateCorrection(ValidationContext context, int iteration) {
        logAction("Generating correction (iteration " + (iteration + 1) + ")");

        String prompt = String.format("""
            Correct the issues in this %s:

            Original Content:
            %s

            Issues to Fix:
            %s

            Previous Correction Attempts:
            %s

            Generate corrected version that:
            1. Fixes all CRITICAL and HIGH severity issues
            2. Addresses MEDIUM issues if possible
            3. Maintains original functionality
            4. Follows best practices
            5. Is production-ready

            Provide ONLY the corrected content.
            """,
            context.getContentType(),
            context.getCorrectedContent(),
            formatIssues(context.getIssues()),
            formatCorrectionHistory(context.getCorrectionHistory())
        );

        return think(prompt)
            .map(correctedContent -> {
                context.getCorrectionHistory().add(CorrectionAttempt.builder()
                    .iteration(iteration + 1)
                    .correctedContent(correctedContent)
                    .timestamp(System.currentTimeMillis())
                    .build());
                context.setCorrectedContent(correctedContent);
                return context;
            });
    }

    /**
     * Validate the correction
     */
    private Mono<ValidationContext> validateCorrection(ValidationContext context) {
        logAction("Validating correction");

        String prompt = String.format("""
            Validate this corrected version:

            Original Issues:
            %s

            Corrected Content:
            %s

            Check:
            1. Are all issues fixed?
            2. Is the content now valid?
            3. Are there any new issues introduced?
            4. Quality of the fix

            Provide validation result.
            """,
            formatIssues(context.getIssues()),
            context.getCorrectedContent()
        );

        return think(prompt)
            .map(revalidation -> {
                List<ValidationIssue> remainingIssues = parseIssues(revalidation);
                context.setIssues(remainingIssues);
                context.setValid(remainingIssues.stream().noneMatch(i ->
                    i.getSeverity().equals("CRITICAL") || i.getSeverity().equals("HIGH")));
                return context;
            });
    }

    /**
     * Reflect on the correction
     */
    private Mono<ValidationContext> reflectOnCorrection(ValidationContext context) {
        String prompt = String.format("""
            Reflect on this correction:

            Remaining Issues: %d
            Valid: %s

            Should we:
            1. Accept this version?
            2. Try another correction iteration?
            3. Report remaining issues?

            Provide recommendation.
            """,
            context.getIssues().size(),
            context.isValid()
        );

        return think(prompt)
            .map(reflection -> {
                context.setNeedsCorrection(!context.isValid() &&
                                          reflection.toLowerCase().contains("try again"));
                return context;
            });
    }

    /**
     * Create success response
     */
    private AgentResponse createSuccessResponse(AgentRequest request, ValidationContext context) {
        Map<String, Object> data = new HashMap<>();
        data.put("valid", context.isValid());
        data.put("issues", context.getIssues());
        data.put("issues_count", context.getIssues().size());
        data.put("corrected", context.getCorrectionHistory().size() > 0);
        data.put("correction_iterations", context.getCorrectionHistory().size());
        data.put("confidence", context.getConfidence());
        data.put("corrected_content", context.getCorrectedContent());
        data.put("validation_result", context.getValidationResult());

        String message = context.isValid()
            ? "Validation passed" +
              (context.getCorrectionHistory().size() > 0
                  ? " after " + context.getCorrectionHistory().size() + " corrections"
                  : "")
            : "Validation failed with " + context.getIssues().size() + " issues";

        return AgentResponse.builder()
            .requestId(request.getId())
            .agentName(getName())
            .success(context.isValid())
            .message(message)
            .data(data)
            .build();
    }

    // Helper methods
    private List<ValidationIssue> parseIssues(String validationResult) {
        List<ValidationIssue> issues = new ArrayList<>();

        // Parse validation result (in production, use structured output)
        String[] lines = validationResult.split("\n");
        for (String line : lines) {
            String lower = line.toLowerCase();
            if (lower.contains("critical") || lower.contains("error") ||
                lower.contains("security") || lower.contains("unsafe")) {
                issues.add(ValidationIssue.builder()
                    .severity("CRITICAL")
                    .description(line)
                    .build());
            } else if (lower.contains("warning") || lower.contains("should")) {
                issues.add(ValidationIssue.builder()
                    .severity("MEDIUM")
                    .description(line)
                    .build());
            }
        }

        return issues;
    }

    private double extractConfidence(String reflection) {
        String lower = reflection.toLowerCase();
        if (lower.contains("very confident") || lower.contains("highly confident")) return 0.9;
        if (lower.contains("confident")) return 0.75;
        if (lower.contains("somewhat") || lower.contains("moderately")) return 0.6;
        if (lower.contains("uncertain") || lower.contains("unsure")) return 0.4;
        return 0.5;
    }

    private String formatIssues(List<ValidationIssue> issues) {
        if (issues.isEmpty()) return "No issues found";

        StringBuilder sb = new StringBuilder();
        for (ValidationIssue issue : issues) {
            sb.append(String.format("[%s] %s\n", issue.getSeverity(), issue.getDescription()));
        }
        return sb.toString();
    }

    private String formatCorrectionHistory(List<CorrectionAttempt> history) {
        if (history.isEmpty()) return "No previous attempts";

        StringBuilder sb = new StringBuilder();
        for (CorrectionAttempt attempt : history) {
            sb.append(String.format("Iteration %d: (truncated)\n", attempt.getIteration()));
        }
        return sb.toString();
    }

    // Data structures
    @Data
    @Builder
    private static class ValidationContext {
        private String originalContent;
        private String correctedContent;
        private String contentType;
        private List<ValidationIssue> issues;
        private String validationResult;
        private boolean valid;
        private String selfReflection;
        private double confidence;
        private boolean needsCorrection;
        private List<CorrectionAttempt> correctionHistory;
    }

    @Data
    @Builder
    private static class ValidationIssue {
        private String severity;  // CRITICAL, HIGH, MEDIUM, LOW
        private String description;
        private Integer lineNumber;
        private String recommendation;
    }

    @Data
    @Builder
    private static class CorrectionAttempt {
        private int iteration;
        private String correctedContent;
        private long timestamp;
    }
}
