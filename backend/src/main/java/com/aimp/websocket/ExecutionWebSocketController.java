package com.aimp.websocket;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.Map;

/**
 * WebSocket controller for real-time execution updates
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class ExecutionWebSocketController {

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Subscribe to execution updates
     */
    @MessageMapping("/subscribe/execution")
    @SendTo("/topic/executions")
    public Map<String, Object> subscribeToExecution(Map<String, Object> request) {
        log.info("Client subscribed to execution updates");
        return Map.of("status", "subscribed");
    }

    /**
     * Send execution update to all subscribers
     */
    public void sendExecutionUpdate(String executionId, Map<String, Object> update) {
        log.debug("Sending execution update for: {}", executionId);
        messagingTemplate.convertAndSend("/topic/executions/" + executionId, update);
    }

    /**
     * Send log entry to subscribers
     */
    public void sendLogEntry(String executionId, String logEntry) {
        log.debug("Sending log entry for execution: {}", executionId);
        messagingTemplate.convertAndSend("/topic/executions/" + executionId + "/logs",
            Map.of("message", logEntry, "timestamp", System.currentTimeMillis()));
    }

    /**
     * Send notification to all users
     */
    public void sendNotification(String message, String type) {
        log.debug("Sending notification: {}", message);
        messagingTemplate.convertAndSend("/topic/notifications",
            Map.of("message", message, "type", type, "timestamp", System.currentTimeMillis()));
    }
}
