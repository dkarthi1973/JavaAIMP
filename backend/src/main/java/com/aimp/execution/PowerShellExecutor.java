package com.aimp.execution;

import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * PowerShell script executor for Windows servers
 * Supports WinRM for remote execution
 */
@Slf4j
@Component
public class PowerShellExecutor {

    private static final String SCRIPT_DIR = "./scripts/powershell";

    /**
     * Execute PowerShell script
     */
    public ExecutionResult executeScript(ExecutionRequest request) {
        log.info("Executing PowerShell script for: {}", request.getExecutionId());

        try {
            // Create directories
            Files.createDirectories(Paths.get(SCRIPT_DIR));

            // Write script to file
            Path scriptPath = writeScriptToFile(request);

            // Execute PowerShell script
            ExecutionResult result = runPowerShellScript(scriptPath, request);

            return result;

        } catch (Exception e) {
            log.error("PowerShell execution failed", e);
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
     * Write script to file
     */
    private Path writeScriptToFile(ExecutionRequest request) throws Exception {
        String filename = "script_" + request.getExecutionId() + ".ps1";
        Path scriptPath = Paths.get(SCRIPT_DIR, filename);

        Files.writeString(scriptPath, request.getScriptContent());
        log.debug("Script written to: {}", scriptPath);

        return scriptPath;
    }

    /**
     * Run PowerShell script
     */
    private ExecutionResult runPowerShellScript(Path scriptPath, ExecutionRequest request)
            throws Exception {

        List<String> command = new ArrayList<>();

        // Determine if running on Windows or using PowerShell Core
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            command.add("powershell.exe");
        } else {
            command.add("pwsh"); // PowerShell Core on Linux/Mac
        }

        command.add("-ExecutionPolicy");
        command.add("Bypass");
        command.add("-File");
        command.add(scriptPath.toString());

        log.info("Executing command: {}", String.join(" ", command));

        ProcessBuilder processBuilder = new ProcessBuilder(command);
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
                log.debug("PowerShell output: {}", line);
            }
        }

        int exitCode = process.waitFor();
        long duration = System.currentTimeMillis() - startTime;

        log.info("PowerShell execution completed with exit code: {} in {}ms",
            exitCode, duration);

        return ExecutionResult.builder()
            .executionId(request.getExecutionId())
            .success(exitCode == 0)
            .output(output.toString())
            .error(exitCode != 0 ? "PowerShell script failed with exit code: " + exitCode : null)
            .returnCode(exitCode)
            .durationMs(duration)
            .build();
    }

    /**
     * Check if PowerShell is installed
     */
    public boolean isPowerShellInstalled() {
        try {
            String command = System.getProperty("os.name").toLowerCase().contains("win")
                ? "powershell.exe"
                : "pwsh";

            ProcessBuilder pb = new ProcessBuilder(command, "-Command", "$PSVersionTable.PSVersion");
            Process process = pb.start();
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            log.warn("PowerShell not found: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Execution request data class
     */
    @Data
    @Builder
    public static class ExecutionRequest {
        private String executionId;
        private String scriptContent;
        private List<String> targetServers;
        private String parameters;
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
