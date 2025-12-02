package com.aimp.api.controller;

import com.aimp.api.dto.ApiResponse;
import com.aimp.api.dto.PlaybookGenerationRequest;
import com.aimp.domain.model.Playbook;
import com.aimp.service.PlaybookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST controller for playbook management
 */
@Slf4j
@RestController
@RequestMapping("/api/playbooks")
@RequiredArgsConstructor
public class PlaybookController {

    private final PlaybookService playbookService;

    /**
     * Get all playbooks
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'OPERATOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<Playbook>>> getAllPlaybooks() {
        log.info("GET /playbooks - Get all playbooks");
        List<Playbook> playbooks = playbookService.getAllPlaybooks();
        return ResponseEntity.ok(ApiResponse.success(playbooks));
    }

    /**
     * Get playbook by ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'OPERATOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<Playbook>> getPlaybookById(@PathVariable Long id) {
        log.info("GET /playbooks/{} - Get playbook by ID", id);
        try {
            Playbook playbook = playbookService.getPlaybookById(id);
            return ResponseEntity.ok(ApiResponse.success(playbook));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Playbook not found", e.getMessage()));
        }
    }

    /**
     * Get published playbooks
     */
    @GetMapping("/published")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'OPERATOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<Playbook>>> getPublishedPlaybooks() {
        log.info("GET /playbooks/published - Get published playbooks");
        List<Playbook> playbooks = playbookService.getPublishedPlaybooks();
        return ResponseEntity.ok(ApiResponse.success(playbooks));
    }

    /**
     * Get AI-generated playbooks
     */
    @GetMapping("/ai-generated")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<Playbook>>> getAiGeneratedPlaybooks() {
        log.info("GET /playbooks/ai-generated - Get AI-generated playbooks");
        List<Playbook> playbooks = playbookService.getAiGeneratedPlaybooks();
        return ResponseEntity.ok(ApiResponse.success(playbooks));
    }

    /**
     * Create playbook manually
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Playbook>> createPlaybook(@Valid @RequestBody Playbook playbook) {
        log.info("POST /playbooks - Create playbook: {}", playbook.getName());
        try {
            Playbook created = playbookService.createPlaybook(playbook);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Playbook created successfully", created));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Failed to create playbook", e.getMessage()));
        }
    }

    /**
     * Generate playbook using AI
     */
    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'ADMIN')")
    public Mono<ResponseEntity<ApiResponse<Playbook>>> generatePlaybook(
        @Valid @RequestBody PlaybookGenerationRequest request
    ) {
        log.info("POST /playbooks/generate - Generate playbook: {}", request.getDescription());

        Map<String, Object> parameters = new HashMap<>();
        if (request.getPlaybookType() != null) {
            parameters.put("playbookType", request.getPlaybookType());
        }
        if (request.getPlatform() != null) {
            parameters.put("platform", request.getPlatform());
        }
        if (request.getVariables() != null) {
            parameters.putAll(request.getVariables());
        }
        if (request.getAdditionalParameters() != null) {
            parameters.putAll(request.getAdditionalParameters());
        }

        return playbookService.generatePlaybook(request.getDescription(), parameters)
            .map(playbook -> ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Playbook generated successfully", playbook)))
            .onErrorResume(error -> Mono.just(
                ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Playbook generation failed", error.getMessage()))
            ));
    }

    /**
     * Validate playbook
     */
    @PostMapping("/{id}/validate")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'ADMIN')")
    public Mono<ResponseEntity<ApiResponse<Map<String, Object>>>> validatePlaybook(@PathVariable Long id) {
        log.info("POST /playbooks/{}/validate - Validate playbook", id);

        return playbookService.validatePlaybook(id)
            .map(result -> ResponseEntity.ok(
                ApiResponse.success("Validation completed", result)))
            .onErrorResume(error -> Mono.just(
                ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Validation failed", error.getMessage()))
            ));
    }

    /**
     * Publish playbook
     */
    @PostMapping("/{id}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Playbook>> publishPlaybook(@PathVariable Long id) {
        log.info("POST /playbooks/{}/publish - Publish playbook", id);
        try {
            Playbook published = playbookService.publishPlaybook(id);
            return ResponseEntity.ok(ApiResponse.success("Playbook published successfully", published));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Failed to publish playbook", e.getMessage()));
        }
    }

    /**
     * Update playbook
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Playbook>> updatePlaybook(
        @PathVariable Long id,
        @RequestBody Playbook playbook
    ) {
        log.info("PUT /playbooks/{} - Update playbook", id);
        try {
            Playbook updated = playbookService.updatePlaybook(id, playbook);
            return ResponseEntity.ok(ApiResponse.success("Playbook updated successfully", updated));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Failed to update playbook", e.getMessage()));
        }
    }

    /**
     * Delete playbook
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deletePlaybook(@PathVariable Long id) {
        log.info("DELETE /playbooks/{} - Delete playbook", id);
        try {
            playbookService.deletePlaybook(id);
            return ResponseEntity.ok(ApiResponse.success("Playbook deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Failed to delete playbook", e.getMessage()));
        }
    }

    /**
     * Clone playbook
     */
    @PostMapping("/{id}/clone")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Playbook>> clonePlaybook(
        @PathVariable Long id,
        @RequestParam String newName
    ) {
        log.info("POST /playbooks/{}/clone - Clone playbook to {}", id, newName);
        try {
            Playbook cloned = playbookService.clonePlaybook(id, newName);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Playbook cloned successfully", cloned));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Failed to clone playbook", e.getMessage()));
        }
    }

    /**
     * Get playbook statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStatistics() {
        log.info("GET /playbooks/statistics - Get playbook statistics");
        Map<String, Object> stats = playbookService.getPlaybookStatistics();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
