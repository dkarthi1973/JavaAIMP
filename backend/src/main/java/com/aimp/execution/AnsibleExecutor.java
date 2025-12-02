package com.aimp.execution;

import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Ansible playbook executor
 * Executes Ansible playbooks on target servers
 */
@Slf4j
@Component
public class AnsibleExecutor {

    private static final String PLAYBOOK_DIR = "./playbooks/generated";
    private static final String INVENTORY_DIR = "./inventory";

    /**
     * Execute Ansible playbook
     */
    public ExecutionResult executePlaybook(ExecutionRequest request) {
        log.info("Executing Ansible playbook for: {}", request.getExecutionId());

        try {
            // Create directories if they don't exist
            createDirectories();

            // Write playbook to file
            Path playbookPath = writePlaybookToFile(request);

            // Write inventory file
            Path inventoryPath = writeInventoryFile(request);

            // Execute ansible-playbook command
            ExecutionResult result = runAnsiblePlaybook(playbookPath, inventoryPath, request);

            // Cleanup temporary files (optional)
            // cleanupFiles(playbookPath, inventoryPath);

            return result;

        } catch (Exception e) {
            log.error("Ansible execution failed", e);
            return ExecutionResult.builder()
                .executionId(request.getExecutionId())
                .success(false)
                .output("")
                .error(e.getMessage())
                .returnCode(1)
                .build();
        }
    }

    /**
     * Create necessary directories
     */
    private void createDirectories() throws IOException {
        Files.createDirectories(Paths.get(PLAYBOOK_DIR));
        Files.createDirectories(Paths.get(INVENTORY_DIR));
    }

    /**
     * Write playbook content to file
     */
    private Path writePlaybookToFile(ExecutionRequest request) throws IOException {
        String filename = "playbook_" + request.getExecutionId() + ".yml";
        Path playbookPath = Paths.get(PLAYBOOK_DIR, filename);

        Files.writeString(playbookPath, request.getPlaybookContent());
        log.debug("Playbook written to: {}", playbookPath);

        return playbookPath;
    }

    /**
     * Write inventory file
     */
    private Path writeInventoryFile(ExecutionRequest request) throws IOException {
        String filename = "inventory_" + request.getExecutionId() + ".ini";
        Path inventoryPath = Paths.get(INVENTORY_DIR, filename);

        StringBuilder inventory = new StringBuilder();
        inventory.append("[target_servers]\n");

        for (String server : request.getTargetServers()) {
            inventory.append(server).append("\n");
        }

        Files.writeString(inventoryPath, inventory.toString());
        log.debug("Inventory written to: {}", inventoryPath);

        return inventoryPath;
    }

    /**
     * Run ansible-playbook command
     */
    private ExecutionResult runAnsiblePlaybook(Path playbookPath, Path inventoryPath,
                                                ExecutionRequest request) throws IOException, InterruptedException {

        List<String> command = new ArrayList<>();
        command.add("ansible-playbook");
        command.add(playbookPath.toString());
        command.add("-i");
        command.add(inventoryPath.toString());

        // Add extra variables if provided
        if (request.getExtraVars() != null && !request.getExtraVars().isEmpty()) {
            command.add("--extra-vars");
            command.add(buildExtraVars(request.getExtraVars()));
        }

        // Add verbosity for debugging
        command.add("-vv");

        log.info("Executing command: {}", String.join(" ", command));

        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.directory(new File("."));
        processBuilder.redirectErrorStream(true);

        long startTime = System.currentTimeMillis();
        Process process = processBuilder.start();

        // Read output
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
                log.debug("Ansible output: {}", line);
            }
        }

        // Wait for completion
        int exitCode = process.waitFor();
        long duration = System.currentTimeMillis() - startTime;

        log.info("Ansible playbook execution completed with exit code: {} in {}ms",
            exitCode, duration);

        return ExecutionResult.builder()
            .executionId(request.getExecutionId())
            .success(exitCode == 0)
            .output(output.toString())
            .error(exitCode != 0 ? "Ansible playbook failed with exit code: " + exitCode : null)
            .returnCode(exitCode)
            .durationMs(duration)
            .build();
    }

    /**
     * Build extra vars string
     */
    private String buildExtraVars(String extraVars) {
        return extraVars;
    }

    /**
     * Check if Ansible is installed
     */
    public boolean isAnsibleInstalled() {
        try {
            ProcessBuilder pb = new ProcessBuilder("ansible", "--version");
            Process process = pb.start();
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            log.warn("Ansible not found: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Get Ansible version
     */
    public String getAnsibleVersion() {
        try {
            ProcessBuilder pb = new ProcessBuilder("ansible", "--version");
            Process process = pb.start();

            BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()));
            String version = reader.readLine();
            reader.close();

            return version != null ? version : "Unknown";
        } catch (Exception e) {
            return "Not installed";
        }
    }

    /**
     * Execution request data class
     */
    @Data
    @Builder
    public static class ExecutionRequest {
        private String executionId;
        private String playbookContent;
        private List<String> targetServers;
        private String extraVars;
    }

    /**
     * Execution result data class
     */
    @Data
    @Builder
    public static class ExecutionResult {
        private String executionId;
        private boolean success;
        private String output;
        private String error;
        private int returnCode;
        private Long durationMs;
    }
}
