package com.aimp.service;

import com.aimp.agent.core.AgentCapability;
import com.aimp.agent.core.AgentRequest;
import com.aimp.agent.core.AgentResponse;
import com.aimp.agent.specialized.SupervisorAgent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * Service for orchestrating AI agents
 * Entry point for all agent-based operations
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgentOrchestrationService {

    private final SupervisorAgent supervisorAgent;
    private final AuditService auditService;

    /**
     * Process a natural language request using the multi-agent system
     */
    public Mono<AgentResponse> processRequest(String description, Map<String, Object> parameters) {
        log.info("Processing agent request: {}", description);

        AgentRequest request = AgentRequest.builder()
            .taskType("USER_REQUEST")
            .description(description)
            .parameters(parameters)
            .requiredCapability(AgentCapability.ORCHESTRATION)
            .build();

        auditService.logAction("AGENT_REQUEST_CREATED", "AgentRequest", request.getId(),
            "User request: " + description);

        return supervisorAgent.execute(request)
            .doOnSuccess(response -> {
                auditService.logAction("AGENT_REQUEST_COMPLETED", "AgentRequest", request.getId(),
                    "Result: " + (response.isSuccess() ? "SUCCESS" : "FAILED"));
            })
            .doOnError(error -> {
                auditService.logFailure("AGENT_REQUEST_FAILED", "AgentRequest", request.getId(),
                    error.getMessage());
            });
    }

    /**
     * Generate a playbook using AI
     */
    public Mono<AgentResponse> generatePlaybook(String description, Map<String, Object> parameters) {
        log.info("Generating playbook: {}", description);

        AgentRequest request = AgentRequest.builder()
            .taskType("GENERATE_PLAYBOOK")
            .description(description)
            .parameters(parameters)
            .requiredCapability(AgentCapability.PLAYBOOK_GENERATION)
            .build();

        return supervisorAgent.execute(request);
    }

    /**
     * Create an execution plan using AI
     */
    public Mono<AgentResponse> createExecutionPlan(String goal, Map<String, Object> context) {
        log.info("Creating execution plan for: {}", goal);

        AgentRequest request = AgentRequest.builder()
            .taskType("CREATE_PLAN")
            .description(goal)
            .parameters(context)
            .requiredCapability(AgentCapability.PLANNING)
            .build();

        return supervisorAgent.execute(request);
    }

    /**
     * Validate content using AI
     */
    public Mono<AgentResponse> validateContent(String content, String type) {
        log.info("Validating {} content", type);

        AgentRequest request = AgentRequest.builder()
            .taskType("VALIDATE")
            .description("Validate " + type)
            .build();

        request.addParameter("content", content);
        request.addParameter("type", type);

        return supervisorAgent.execute(request);
    }

    /**
     * Chat with AI assistant
     */
    public Mono<AgentResponse> chat(String message, String conversationId) {
        log.info("Chat message from conversation: {}", conversationId);

        AgentRequest request = AgentRequest.builder()
            .taskType("CHAT")
            .description(message)
            .build();

        request.addParameter("conversation_id", conversationId);

        return supervisorAgent.execute(request);
    }

    /**
     * Get agent health status
     */
    public Map<String, String> getAgentHealth() {
        return Map.of(
            "supervisor", supervisorAgent.getStatus().name(),
            "overall_health", "HEALTHY"
        );
    }
}
