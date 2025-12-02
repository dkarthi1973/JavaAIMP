package com.aimp.api.controller;

import com.aimp.agent.core.AgentResponse;
import com.aimp.api.dto.ApiResponse;
import com.aimp.api.dto.ChatRequest;
import com.aimp.service.AgentOrchestrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

/**
 * REST controller for AI agent operations
 */
@Slf4j
@RestController
@RequestMapping("/api/agents")
@RequiredArgsConstructor
public class AgentController {

    private final AgentOrchestrationService agentOrchestrationService;

    /**
     * Chat with AI assistant
     */
    @PostMapping("/chat")
    @PreAuthorize("hasAnyRole('OPERATOR', 'DEVELOPER', 'ADMIN')")
    public Mono<ResponseEntity<ApiResponse<Map<String, Object>>>> chat(
        @Valid @RequestBody ChatRequest request
    ) {
        log.info("POST /agents/chat - Chat message: {}", request.getMessage());

        return agentOrchestrationService.chat(request.getMessage(), request.getConversationId())
            .map(response -> {
                Map<String, Object> data = new HashMap<>();
                data.put("message", response.getMessage());
                data.put("agent_response", response);

                return ResponseEntity.ok(ApiResponse.success(data));
            })
            .onErrorResume(error -> Mono.just(
                ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Chat failed", error.getMessage()))
            ));
    }

    /**
     * Process natural language request
     */
    @PostMapping("/process")
    @PreAuthorize("hasAnyRole('OPERATOR', 'DEVELOPER', 'ADMIN')")
    public Mono<ResponseEntity<ApiResponse<AgentResponse>>> processRequest(
        @RequestParam String description,
        @RequestBody(required = false) Map<String, Object> parameters
    ) {
        log.info("POST /agents/process - Process request: {}", description);

        return agentOrchestrationService.processRequest(description, parameters)
            .map(response -> ResponseEntity.ok(
                ApiResponse.success("Request processed", response)))
            .onErrorResume(error -> Mono.just(
                ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Processing failed", error.getMessage()))
            ));
    }

    /**
     * Get agent health status
     */
    @GetMapping("/health")
    @PreAuthorize("hasAnyRole('OPERATOR', 'DEVELOPER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, String>>> getAgentHealth() {
        log.info("GET /agents/health - Get agent health");
        Map<String, String> health = agentOrchestrationService.getAgentHealth();
        return ResponseEntity.ok(ApiResponse.success(health));
    }
}
