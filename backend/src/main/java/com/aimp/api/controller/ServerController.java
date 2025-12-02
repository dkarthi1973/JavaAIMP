package com.aimp.api.controller;

import com.aimp.api.dto.ApiResponse;
import com.aimp.domain.model.Server;
import com.aimp.service.ServerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for server management
 */
@Slf4j
@RestController
@RequestMapping("/api/servers")
@RequiredArgsConstructor
public class ServerController {

    private final ServerService serverService;

    /**
     * Get all servers
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('OPERATOR', 'DEVELOPER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<Server>>> getAllServers() {
        log.info("GET /servers - Get all servers");
        List<Server> servers = serverService.getAllServers();
        return ResponseEntity.ok(ApiResponse.success(servers));
    }

    /**
     * Get server by ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('OPERATOR', 'DEVELOPER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Server>> getServerById(@PathVariable Long id) {
        log.info("GET /servers/{} - Get server by ID", id);
        try {
            Server server = serverService.getServerById(id);
            return ResponseEntity.ok(ApiResponse.success(server));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Server not found", e.getMessage()));
        }
    }

    /**
     * Register new server
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Server>> registerServer(@Valid @RequestBody Server server) {
        log.info("POST /servers - Register server: {}", server.getHostname());
        try {
            Server registered = serverService.registerServer(server);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Server registered successfully", registered));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Failed to register server", e.getMessage()));
        }
    }

    /**
     * Update server
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Server>> updateServer(
        @PathVariable Long id,
        @RequestBody Server server
    ) {
        log.info("PUT /servers/{} - Update server", id);
        try {
            Server updated = serverService.updateServer(id, server);
            return ResponseEntity.ok(ApiResponse.success("Server updated successfully", updated));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Failed to update server", e.getMessage()));
        }
    }

    /**
     * Delete server
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteServer(@PathVariable Long id) {
        log.info("DELETE /servers/{} - Delete server", id);
        try {
            serverService.deleteServer(id);
            return ResponseEntity.ok(ApiResponse.success("Server deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Failed to delete server", e.getMessage()));
        }
    }

    /**
     * Get server statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('OPERATOR', 'DEVELOPER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStatistics() {
        log.info("GET /servers/statistics - Get server statistics");
        Map<String, Object> stats = serverService.getServerStatistics();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
