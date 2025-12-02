package com.aimp.agent.core;

import reactor.core.publisher.Mono;

/**
 * Base interface for all agents in the multi-agent system
 * Agents are specialized AI components that handle specific tasks
 */
public interface Agent {

    /**
     * Get the unique name of this agent
     */
    String getName();

    /**
     * Get the capability/specialty of this agent
     */
    AgentCapability getCapability();

    /**
     * Execute a task for this agent
     * Returns a Mono for reactive/async processing
     */
    Mono<AgentResponse> execute(AgentRequest request);

    /**
     * Check if this agent can handle the given request
     */
    boolean canHandle(AgentRequest request);

    /**
     * Get the current status of this agent
     */
    default AgentStatus getStatus() {
        return AgentStatus.IDLE;
    }

    /**
     * Agent status enum
     */
    enum AgentStatus {
        IDLE,
        BUSY,
        ERROR,
        UNAVAILABLE
    }
}
