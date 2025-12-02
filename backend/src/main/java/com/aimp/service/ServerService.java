package com.aimp.service;

import com.aimp.domain.model.Server;
import com.aimp.domain.repository.ServerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service for managing servers and infrastructure
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ServerService {

    private final ServerRepository serverRepository;
    private final AuditService auditService;

    /**
     * Get all servers
     */
    public List<Server> getAllServers() {
        log.debug("Fetching all servers");
        return serverRepository.findAll();
    }

    /**
     * Get server by ID
     */
    public Server getServerById(Long id) {
        log.debug("Fetching server by id: {}", id);
        return serverRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Server not found: " + id));
    }

    /**
     * Get server by hostname
     */
    public Server getServerByHostname(String hostname) {
        log.debug("Fetching server by hostname: {}", hostname);
        return serverRepository.findByHostname(hostname)
            .orElseThrow(() -> new RuntimeException("Server not found: " + hostname));
    }

    /**
     * Get servers by status
     */
    public List<Server> getServersByStatus(Server.ServerStatus status) {
        log.debug("Fetching servers by status: {}", status);
        return serverRepository.findByStatus(status);
    }

    /**
     * Get servers by platform
     */
    public List<Server> getServersByPlatform(Server.Platform platform) {
        log.debug("Fetching servers by platform: {}", platform);
        return serverRepository.findByPlatform(platform);
    }

    /**
     * Get servers by environment
     */
    public List<Server> getServersByEnvironment(Server.Environment environment) {
        log.debug("Fetching servers by environment: {}", environment);
        return serverRepository.findByEnvironment(environment);
    }

    /**
     * Register new server
     */
    @Transactional
    public Server registerServer(Server server) {
        log.info("Registering server: {}", server.getHostname());

        server.setStatus(Server.ServerStatus.ACTIVE);
        Server saved = serverRepository.save(server);

        auditService.logAction("SERVER_REGISTERED", "Server", saved.getId().toString(),
            "Registered server: " + saved.getHostname());

        return saved;
    }

    /**
     * Update server
     */
    @Transactional
    public Server updateServer(Long id, Server updatedServer) {
        log.info("Updating server: {}", id);

        Server existing = getServerById(id);

        if (updatedServer.getHostname() != null) {
            existing.setHostname(updatedServer.getHostname());
        }
        if (updatedServer.getIpAddress() != null) {
            existing.setIpAddress(updatedServer.getIpAddress());
        }
        if (updatedServer.getOperatingSystem() != null) {
            existing.setOperatingSystem(updatedServer.getOperatingSystem());
        }
        if (updatedServer.getEnvironment() != null) {
            existing.setEnvironment(updatedServer.getEnvironment());
        }
        if (updatedServer.getDescription() != null) {
            existing.setDescription(updatedServer.getDescription());
        }

        Server saved = serverRepository.save(existing);
        auditService.logAction("SERVER_UPDATED", "Server", id.toString(),
            "Updated server: " + existing.getHostname());

        return saved;
    }

    /**
     * Delete server
     */
    @Transactional
    public void deleteServer(Long id) {
        log.info("Deleting server: {}", id);

        Server server = getServerById(id);
        serverRepository.deleteById(id);

        auditService.logAction("SERVER_DELETED", "Server", id.toString(),
            "Deleted server: " + server.getHostname());
    }

    /**
     * Decommission server
     */
    @Transactional
    public Server decommissionServer(Long id) {
        log.info("Decommissioning server: {}", id);

        Server server = getServerById(id);
        server.setStatus(Server.ServerStatus.DECOMMISSIONED);

        Server saved = serverRepository.save(server);
        auditService.logAction("SERVER_DECOMMISSIONED", "Server", id.toString(),
            "Decommissioned server: " + server.getHostname());

        return saved;
    }

    /**
     * Get server statistics
     */
    public Map<String, Object> getServerStatistics() {
        log.debug("Calculating server statistics");

        long total = serverRepository.count();
        long active = serverRepository.countByStatus(Server.ServerStatus.ACTIVE);
        long linux = serverRepository.findByPlatform(Server.Platform.LINUX).size();
        long windows = serverRepository.findByPlatform(Server.Platform.WINDOWS).size();

        Map<String, Object> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("active", active);
        stats.put("linux", linux);
        stats.put("windows", windows);
        stats.put("by_environment", getServerCountByEnvironment());

        return stats;
    }

    /**
     * Get server count by environment
     */
    private Map<String, Long> getServerCountByEnvironment() {
        Map<String, Long> counts = new HashMap<>();
        for (Server.Environment env : Server.Environment.values()) {
            long count = serverRepository.findByEnvironment(env).size();
            counts.put(env.name(), count);
        }
        return counts;
    }
}
