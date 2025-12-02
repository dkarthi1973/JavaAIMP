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
 * Message object for agent-to-agent communication
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentMessage {

    @Builder.Default
    private String id = UUID.randomUUID().toString();

    private String fromAgent;

    private String toAgent;

    @Builder.Default
    private MessageType type = MessageType.INFO;

    private String content;

    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

    @Builder.Default
    private Instant timestamp = Instant.now();

    public enum MessageType {
        REQUEST,
        RESPONSE,
        INFO,
        COMMAND,
        NOTIFICATION,
        ERROR
    }

    /**
     * Create an info message
     */
    public static AgentMessage info(String fromAgent, String toAgent, String content) {
        return AgentMessage.builder()
            .fromAgent(fromAgent)
            .toAgent(toAgent)
            .type(MessageType.INFO)
            .content(content)
            .build();
    }

    /**
     * Create a request message
     */
    public static AgentMessage request(String fromAgent, String toAgent, String content) {
        return AgentMessage.builder()
            .fromAgent(fromAgent)
            .toAgent(toAgent)
            .type(MessageType.REQUEST)
            .content(content)
            .build();
    }

    /**
     * Create a response message
     */
    public static AgentMessage response(String fromAgent, String toAgent, String content) {
        return AgentMessage.builder()
            .fromAgent(fromAgent)
            .toAgent(toAgent)
            .type(MessageType.RESPONSE)
            .content(content)
            .build();
    }
}
