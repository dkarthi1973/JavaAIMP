package com.aimp.agent.core;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Response object from agent execution
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentResponse {

    private String requestId;

    private String agentName;

    @Builder.Default
    private boolean success = true;

    private String message;

    @Builder.Default
    private Map<String, Object> data = new HashMap<>();

    private String error;

    @Builder.Default
    private Instant timestamp = Instant.now();

    private Long executionTimeMs;

    /**
     * Create a success response
     */
    public static AgentResponse success(String message) {
        return AgentResponse.builder()
            .success(true)
            .message(message)
            .build();
    }

    /**
     * Create a success response with data
     */
    public static AgentResponse success(String message, Map<String, Object> data) {
        return AgentResponse.builder()
            .success(true)
            .message(message)
            .data(data)
            .build();
    }

    /**
     * Create an error response
     */
    public static AgentResponse error(String message, String error) {
        return AgentResponse.builder()
            .success(false)
            .message(message)
            .error(error)
            .build();
    }

    /**
     * Add data to the response
     */
    public AgentResponse addData(String key, Object value) {
        if (this.data == null) {
            this.data = new HashMap<>();
        }
        this.data.put(key, value);
        return this;
    }

    /**
     * Get data from the response
     */
    @SuppressWarnings("unchecked")
    public <T> T getData(String key, Class<T> type) {
        Object value = data != null ? data.get(key) : null;
        if (value != null && type.isInstance(value)) {
            return (T) value;
        }
        return null;
    }
}
