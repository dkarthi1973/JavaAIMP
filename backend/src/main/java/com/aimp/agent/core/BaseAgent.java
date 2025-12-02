package com.aimp.agent.core;

import com.aimp.agent.orchestration.AgentCommunicator;
import com.aimp.agent.orchestration.ModelContextManager;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import reactor.core.publisher.Mono;

import java.time.Instant;

/**
 * Base abstract class for all agents
 * Provides common functionality for reasoning, communication, and context management
 */
@Slf4j
@Getter
public abstract class BaseAgent implements Agent {

    protected final ChatClient chatClient;
    protected final AgentCommunicator communicator;
    protected final ModelContextManager contextManager;
    private Agent.AgentStatus status = AgentStatus.IDLE;

    protected BaseAgent(
        ChatClient chatClient,
        AgentCommunicator communicator,
        ModelContextManager contextManager
    ) {
        this.chatClient = chatClient;
        this.communicator = communicator;
        this.contextManager = contextManager;
    }

    @Override
    public abstract String getName();

    @Override
    public abstract AgentCapability getCapability();

    @Override
    public abstract Mono<AgentResponse> execute(AgentRequest request);

    @Override
    public boolean canHandle(AgentRequest request) {
        return request.getRequiredCapability() == null ||
               request.getRequiredCapability() == getCapability();
    }

    /**
     * Use LLM to reason about a problem
     * Implements the "Think" part of ReAct pattern
     */
    protected Mono<String> think(String prompt) {
        log.debug("{} is thinking about: {}", getName(), prompt);

        return Mono.fromCallable(() -> {
            try {
                return chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();
            } catch (Exception e) {
                log.error("Error during thinking: {}", e.getMessage());
                throw new RuntimeException("Thinking failed: " + e.getMessage(), e);
            }
        });
    }

    /**
     * Use LLM to reason with system context
     */
    protected Mono<String> thinkWithContext(String systemPrompt, String userPrompt) {
        log.debug("{} is thinking with context", getName());

        return Mono.fromCallable(() -> {
            try {
                return chatClient.prompt()
                    .system(systemPrompt)
                    .user(userPrompt)
                    .call()
                    .content();
            } catch (Exception e) {
                log.error("Error during contextual thinking: {}", e.getMessage());
                throw new RuntimeException("Contextual thinking failed: " + e.getMessage(), e);
            }
        });
    }

    /**
     * Send a message to another agent (A2A communication)
     */
    protected Mono<Void> sendMessage(Agent targetAgent, AgentMessage message) {
        return communicator.send(targetAgent.getName(), message);
    }

    /**
     * Request a response from another agent
     */
    protected Mono<AgentResponse> requestFromAgent(Agent targetAgent, AgentRequest request) {
        return communicator.requestResponse(targetAgent.getName(), request);
    }

    /**
     * Update agent context (MCP - Model Context Protocol)
     */
    protected void updateContext(String contextId, String key, Object value) {
        contextManager.updateContext(contextId, key, value);
    }

    /**
     * Get from agent context
     */
    protected Object getFromContext(String contextId, String key) {
        return contextManager.getFromContext(contextId, key);
    }

    /**
     * Create a standard response for this agent
     */
    protected AgentResponse createResponse(AgentRequest request, boolean success, String message) {
        return AgentResponse.builder()
            .requestId(request.getId())
            .agentName(getName())
            .success(success)
            .message(message)
            .timestamp(Instant.now())
            .build();
    }

    /**
     * Set agent status
     */
    protected void setStatus(AgentStatus status) {
        this.status = status;
        log.debug("{} status changed to: {}", getName(), status);
    }

    /**
     * Log agent action
     */
    protected void logAction(String action) {
        log.info("[{}] {}", getName(), action);
    }

    /**
     * Log agent error
     */
    protected void logError(String error, Exception e) {
        log.error("[{}] Error: {} - {}", getName(), error, e.getMessage(), e);
    }
}
