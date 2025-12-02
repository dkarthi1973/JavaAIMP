package com.aimp.agent.core;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Request object for agent execution
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentRequest {

    @Builder.Default
    private String id = UUID.randomUUID().toString();

    private String taskType;

    private String description;

    @Builder.Default
    private Map<String, Object> parameters = new HashMap<>();

    private AgentCapability requiredCapability;

    @Builder.Default
    private Instant timestamp = Instant.now();

    private String initiatedBy;

    @Builder.Default
    private Priority priority = Priority.NORMAL;

    private String contextId; // For sharing context across agents

    public enum Priority {
        LOW,
        NORMAL,
        HIGH,
        URGENT
    }

    /**
     * Add a parameter to the request
     */
    public AgentRequest addParameter(String key, Object value) {
        this.parameters.put(key, value);
        return this;
    }

    /**
     * Get a parameter from the request
     */
    @SuppressWarnings("unchecked")
    public <T> T getParameter(String key, Class<T> type) {
        Object value = parameters.get(key);
        if (value != null && type.isInstance(value)) {
            return (T) value;
        }
        return null;
    }
}
