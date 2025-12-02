package com.aimp.agent.orchestration;

import com.aimp.agent.core.AgentMessage;
import com.aimp.agent.core.AgentRequest;
import com.aimp.agent.core.AgentResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AgentCommunicator provides Agent-to-Agent (A2A) communication
 * Enables agents to send messages and request responses from each other
 */
@Slf4j
@Component
public class AgentCommunicator {

    private final Map<String, Sinks.Many<AgentMessage>> agentSinks = new ConcurrentHashMap<>();
    private final Map<String, Sinks.Many<AgentResponse>> responseSinks = new ConcurrentHashMap<>();

    /**
     * Send a message to a target agent
     */
    public Mono<Void> send(String targetAgent, AgentMessage message) {
        log.debug("Sending message from {} to {}: {}",
            message.getFromAgent(), targetAgent, message.getType());

        return Mono.fromRunnable(() -> {
            Sinks.Many<AgentMessage> sink = agentSinks.computeIfAbsent(
                targetAgent,
                k -> Sinks.many().multicast().onBackpressureBuffer()
            );

            sink.tryEmitNext(message);
        });
    }

    /**
     * Subscribe to messages for a specific agent
     */
    public Flux<AgentMessage> subscribe(String agentName) {
        Sinks.Many<AgentMessage> sink = agentSinks.computeIfAbsent(
            agentName,
            k -> Sinks.many().multicast().onBackpressureBuffer()
        );

        return sink.asFlux();
    }

    /**
     * Request-response pattern for agent communication
     */
    public Mono<AgentResponse> requestResponse(String targetAgent, AgentRequest request) {
        log.debug("Requesting response from {}", targetAgent);

        // In a full implementation, this would route to the actual agent
        // For now, return a placeholder
        return Mono.just(AgentResponse.builder()
            .requestId(request.getId())
            .agentName(targetAgent)
            .success(true)
            .message("Request processed by " + targetAgent)
            .build());
    }

    /**
     * Publish a response to listeners
     */
    public void publishResponse(String requestId, AgentResponse response) {
        Sinks.Many<AgentResponse> sink = responseSinks.computeIfAbsent(
            requestId,
            k -> Sinks.many().replay().latest()
        );

        sink.tryEmitNext(response);
    }

    /**
     * Wait for a response to a specific request
     */
    public Mono<AgentResponse> waitForResponse(String requestId) {
        Sinks.Many<AgentResponse> sink = responseSinks.computeIfAbsent(
            requestId,
            k -> Sinks.many().replay().latest()
        );

        return sink.asFlux().next();
    }

    /**
     * Broadcast a message to all agents
     */
    public Mono<Void> broadcast(AgentMessage message) {
        log.debug("Broadcasting message from {}: {}", message.getFromAgent(), message.getType());

        return Mono.fromRunnable(() ->
            agentSinks.values().forEach(sink -> sink.tryEmitNext(message))
        );
    }

    /**
     * Clear message history for an agent
     */
    public void clear(String agentName) {
        agentSinks.remove(agentName);
        log.debug("Cleared message queue for agent: {}", agentName);
    }
}
