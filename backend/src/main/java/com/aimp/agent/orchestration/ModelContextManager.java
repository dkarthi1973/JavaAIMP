package com.aimp.agent.orchestration;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ModelContextManager implements Model Context Protocol (MCP)
 * Manages shared context and state between agents
 */
@Slf4j
@Component
public class ModelContextManager {

    private final Map<String, AgentContext> contexts = new ConcurrentHashMap<>();

    /**
     * Get context for a specific agent or conversation
     */
    public AgentContext getContext(String contextId) {
        return contexts.computeIfAbsent(contextId, AgentContext::new);
    }

    /**
     * Update context with new data
     */
    public void updateContext(String contextId, String key, Object value) {
        AgentContext context = getContext(contextId);
        context.getMemory().put(key, value);
        context.setLastUpdated(Instant.now());

        log.debug("Updated context {} with key: {}", contextId, key);
    }

    /**
     * Get value from context
     */
    public Object getFromContext(String contextId, String key) {
        AgentContext context = contexts.get(contextId);
        return context != null ? context.getMemory().get(key) : null;
    }

    /**
     * Share context between agents
     */
    public void shareContext(String fromContextId, String toContextId, String key) {
        AgentContext fromContext = contexts.get(fromContextId);
        if (fromContext != null && fromContext.getMemory().containsKey(key)) {
            updateContext(toContextId, key, fromContext.getMemory().get(key));
            log.debug("Shared context from {} to {} for key: {}", fromContextId, toContextId, key);
        }
    }

    /**
     * Merge contexts
     */
    public void mergeContexts(String targetContextId, String sourceContextId) {
        AgentContext sourceContext = contexts.get(sourceContextId);
        if (sourceContext != null) {
            AgentContext targetContext = getContext(targetContextId);
            targetContext.getMemory().putAll(sourceContext.getMemory());
            targetContext.getHistory().addAll(sourceContext.getHistory());
            targetContext.setLastUpdated(Instant.now());

            log.debug("Merged context from {} to {}", sourceContextId, targetContextId);
        }
    }

    /**
     * Add message to context history
     */
    public void addToHistory(String contextId, String message) {
        AgentContext context = getContext(contextId);
        context.getHistory().add(new HistoryEntry(message, Instant.now()));
    }

    /**
     * Clear context
     */
    public void clearContext(String contextId) {
        contexts.remove(contextId);
        log.debug("Cleared context: {}", contextId);
    }

    /**
     * Get all context IDs
     */
    public List<String> getAllContextIds() {
        return new ArrayList<>(contexts.keySet());
    }

    /**
     * Agent Context data structure
     */
    @Data
    public static class AgentContext {
        private final String contextId;
        private final Map<String, Object> memory = new ConcurrentHashMap<>();
        private final List<HistoryEntry> history = new ArrayList<>();
        private Instant createdAt = Instant.now();
        private Instant lastUpdated = Instant.now();
        private String state;

        public AgentContext(String contextId) {
            this.contextId = contextId;
        }
    }

    /**
     * History entry data structure
     */
    @Data
    public static class HistoryEntry {
        private final String message;
        private final Instant timestamp;
    }
}
