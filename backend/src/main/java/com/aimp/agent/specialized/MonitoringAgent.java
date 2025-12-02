package com.aimp.agent.specialized;

import com.aimp.agent.core.*;
import com.aimp.agent.orchestration.AgentCommunicator;
import com.aimp.agent.orchestration.ModelContextManager;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Monitoring Agent - Monitors executions and predicts issues using AI
 * Provides real-time health checks and predictive analytics
 */
@Slf4j
@Component
public class MonitoringAgent extends BaseAgent {

    private final Map<String, ExecutionMonitor> activeMonitors = new ConcurrentHashMap<>();

    public MonitoringAgent(
        @Qualifier("llamaChatClient") ChatClient chatClient,
        AgentCommunicator communicator,
        ModelContextManager contextManager
    ) {
        super(chatClient, communicator, contextManager);
    }

    @Override
    public String getName() {
        return "MonitoringAgent";
    }

    @Override
    public AgentCapability getCapability() {
        return AgentCapability.MONITORING;
    }

    @Override
    public Mono<AgentResponse> execute(AgentRequest request) {
        logAction("Starting monitoring for: " + request.getDescription());
        setStatus(AgentStatus.BUSY);

        String action = request.getParameter("action", String.class);

        return switch (action != null ? action : "START") {
            case "START" -> startMonitoring(request);
            case "CHECK" -> checkHealth(request);
            case "PREDICT" -> predictIssues(request);
            case "STOP" -> stopMonitoring(request);
            default -> Mono.just(AgentResponse.error("Unknown action: " + action, ""));
        };
    }

    /**
     * Start monitoring an execution
     */
    private Mono<AgentResponse> startMonitoring(AgentRequest request) {
        String executionId = request.getParameter("execution_id", String.class);
        if (executionId == null) {
            executionId = request.getId();
        }

        ExecutionMonitor monitor = ExecutionMonitor.builder()
            .executionId(executionId)
            .startTime(Instant.now())
            .status("RUNNING")
            .metrics(new ArrayList<>())
            .healthChecks(new ArrayList<>())
            .predictions(new ArrayList<>())
            .build();

        activeMonitors.put(executionId, monitor);
        logAction("Started monitoring execution: " + executionId);

        Map<String, Object> data = new HashMap<>();
        data.put("execution_id", executionId);
        data.put("monitoring_active", true);

        return Mono.just(AgentResponse.success(
            "Monitoring started for execution: " + executionId,
            data
        ));
    }

    /**
     * Check health of an execution
     */
    private Mono<AgentResponse> checkHealth(AgentRequest request) {
        String executionId = request.getParameter("execution_id", String.class);
        ExecutionMonitor monitor = activeMonitors.get(executionId);

        if (monitor == null) {
            return Mono.just(AgentResponse.error(
                "No active monitoring for execution: " + executionId,
                "NOT_FOUND"
            ));
        }

        return performHealthCheck(monitor)
            .flatMap(healthCheck -> analyzeHealth(monitor, healthCheck))
            .map(analysis -> {
                Map<String, Object> data = new HashMap<>();
                data.put("execution_id", executionId);
                data.put("health_status", analysis.getStatus());
                data.put("issues_detected", analysis.getIssues());
                data.put("recommendations", analysis.getRecommendations());

                return AgentResponse.success(
                    "Health check completed: " + analysis.getStatus(),
                    data
                );
            });
    }

    /**
     * Predict potential issues using AI
     */
    private Mono<AgentResponse> predictIssues(AgentRequest request) {
        String executionId = request.getParameter("execution_id", String.class);
        ExecutionMonitor monitor = activeMonitors.get(executionId);

        if (monitor == null) {
            return Mono.just(AgentResponse.error(
                "No active monitoring for execution: " + executionId,
                "NOT_FOUND"
            ));
        }

        return analyzeTrends(monitor)
            .flatMap(this::generatePredictions)
            .map(predictions -> {
                monitor.getPredictions().addAll(predictions);

                Map<String, Object> data = new HashMap<>();
                data.put("execution_id", executionId);
                data.put("predictions", predictions);
                data.put("risk_level", calculateRiskLevel(predictions));

                return AgentResponse.success(
                    "Generated " + predictions.size() + " predictions",
                    data
                );
            });
    }

    /**
     * Stop monitoring an execution
     */
    private Mono<AgentResponse> stopMonitoring(AgentRequest request) {
        String executionId = request.getParameter("execution_id", String.class);
        ExecutionMonitor monitor = activeMonitors.remove(executionId);

        if (monitor == null) {
            return Mono.just(AgentResponse.error(
                "No active monitoring for execution: " + executionId,
                "NOT_FOUND"
            ));
        }

        monitor.setEndTime(Instant.now());
        logAction("Stopped monitoring execution: " + executionId);

        Map<String, Object> data = new HashMap<>();
        data.put("execution_id", executionId);
        data.put("total_metrics", monitor.getMetrics().size());
        data.put("total_health_checks", monitor.getHealthChecks().size());
        data.put("duration_seconds", monitor.getEndTime().getEpochSecond() -
                                    monitor.getStartTime().getEpochSecond());

        return Mono.just(AgentResponse.success(
            "Monitoring stopped for execution: " + executionId,
            data
        ));
    }

    /**
     * Perform health check on execution
     */
    private Mono<HealthCheck> performHealthCheck(ExecutionMonitor monitor) {
        logAction("Performing health check for: " + monitor.getExecutionId());

        // Simulate collecting metrics
        HealthCheck healthCheck = HealthCheck.builder()
            .timestamp(Instant.now())
            .cpuUsage(Math.random() * 100)
            .memoryUsage(Math.random() * 100)
            .diskUsage(Math.random() * 100)
            .networkLatency(Math.random() * 1000)
            .errorRate(Math.random() * 0.1)
            .responseTime(Math.random() * 5000)
            .build();

        monitor.getHealthChecks().add(healthCheck);
        return Mono.just(healthCheck);
    }

    /**
     * Analyze health using AI
     */
    private Mono<HealthAnalysis> analyzeHealth(ExecutionMonitor monitor, HealthCheck healthCheck) {
        String prompt = String.format("""
            Analyze this execution health:

            Execution ID: %s
            Duration: %d seconds

            Current Metrics:
            - CPU Usage: %.2f%%
            - Memory Usage: %.2f%%
            - Disk Usage: %.2f%%
            - Network Latency: %.2f ms
            - Error Rate: %.4f
            - Response Time: %.2f ms

            Historical Health Checks: %d

            Analyze:
            1. Overall health status (HEALTHY, DEGRADED, UNHEALTHY)
            2. Any issues or anomalies detected
            3. Recommendations for improvement
            4. Whether intervention is needed

            Provide structured analysis.
            """,
            monitor.getExecutionId(),
            Instant.now().getEpochSecond() - monitor.getStartTime().getEpochSecond(),
            healthCheck.getCpuUsage(),
            healthCheck.getMemoryUsage(),
            healthCheck.getDiskUsage(),
            healthCheck.getNetworkLatency(),
            healthCheck.getErrorRate(),
            healthCheck.getResponseTime(),
            monitor.getHealthChecks().size()
        );

        return think(prompt)
            .map(analysis -> HealthAnalysis.builder()
                .status(extractStatus(analysis))
                .issues(extractIssues(analysis))
                .recommendations(extractRecommendations(analysis))
                .interventionNeeded(analysis.toLowerCase().contains("intervention") ||
                                   analysis.toLowerCase().contains("action required"))
                .build());
    }

    /**
     * Analyze trends from historical data
     */
    private Mono<TrendAnalysis> analyzeTrends(ExecutionMonitor monitor) {
        String prompt = String.format("""
            Analyze trends for this execution:

            Execution ID: %s
            Total Health Checks: %d
            Duration: %d seconds

            Recent Metrics:
            %s

            Identify:
            1. Trends (improving, degrading, stable)
            2. Patterns or cycles
            3. Anomalies
            4. Potential future issues

            Provide trend analysis.
            """,
            monitor.getExecutionId(),
            monitor.getHealthChecks().size(),
            Instant.now().getEpochSecond() - monitor.getStartTime().getEpochSecond(),
            formatRecentMetrics(monitor.getHealthChecks())
        );

        return think(prompt)
            .map(analysis -> TrendAnalysis.builder()
                .trend(extractTrend(analysis))
                .patterns(extractPatterns(analysis))
                .anomalies(extractAnomalies(analysis))
                .analysis(analysis)
                .build());
    }

    /**
     * Generate predictions using AI
     */
    private Mono<List<Prediction>> generatePredictions(TrendAnalysis trends) {
        String prompt = String.format("""
            Based on these trends, predict potential issues:

            Trend: %s
            Patterns: %s
            Anomalies: %s

            Analysis:
            %s

            Predict:
            1. Likelihood of failure
            2. Performance bottlenecks
            3. Resource exhaustion
            4. Timing issues

            Provide predictions with probability and timeframe.
            """,
            trends.getTrend(),
            trends.getPatterns(),
            trends.getAnomalies(),
            trends.getAnalysis()
        );

        return think(prompt)
            .map(this::parsePredictions);
    }

    /**
     * Scheduled monitoring for all active executions
     */
    @Scheduled(fixedRate = 10000) // Every 10 seconds
    public void scheduledMonitoring() {
        if (activeMonitors.isEmpty()) {
            return;
        }

        logAction("Scheduled monitoring check for " + activeMonitors.size() + " executions");

        activeMonitors.values().forEach(monitor -> {
            performHealthCheck(monitor)
                .flatMap(healthCheck -> analyzeHealth(monitor, healthCheck))
                .subscribe(
                    analysis -> {
                        if (analysis.isInterventionNeeded()) {
                            logAction("ALERT: Intervention needed for " + monitor.getExecutionId());
                            // In production, trigger alerts, notifications, etc.
                        }
                    },
                    error -> logError("Health check failed", (Exception) error)
                );
        });
    }

    // Helper methods
    private String extractStatus(String analysis) {
        String lower = analysis.toLowerCase();
        if (lower.contains("unhealthy") || lower.contains("critical")) return "UNHEALTHY";
        if (lower.contains("degraded") || lower.contains("warning")) return "DEGRADED";
        return "HEALTHY";
    }

    private List<String> extractIssues(String analysis) {
        List<String> issues = new ArrayList<>();
        analysis.lines()
            .filter(line -> line.toLowerCase().contains("issue") ||
                          line.toLowerCase().contains("problem") ||
                          line.toLowerCase().contains("warning"))
            .forEach(issues::add);
        return issues;
    }

    private List<String> extractRecommendations(String analysis) {
        List<String> recommendations = new ArrayList<>();
        analysis.lines()
            .filter(line -> line.toLowerCase().contains("recommend") ||
                          line.toLowerCase().contains("should") ||
                          line.toLowerCase().contains("suggest"))
            .forEach(recommendations::add);
        return recommendations;
    }

    private String extractTrend(String analysis) {
        String lower = analysis.toLowerCase();
        if (lower.contains("improving") || lower.contains("better")) return "IMPROVING";
        if (lower.contains("degrading") || lower.contains("worse")) return "DEGRADING";
        return "STABLE";
    }

    private List<String> extractPatterns(String analysis) {
        List<String> patterns = new ArrayList<>();
        analysis.lines()
            .filter(line -> line.toLowerCase().contains("pattern") ||
                          line.toLowerCase().contains("cycle"))
            .forEach(patterns::add);
        return patterns;
    }

    private List<String> extractAnomalies(String analysis) {
        List<String> anomalies = new ArrayList<>();
        analysis.lines()
            .filter(line -> line.toLowerCase().contains("anomal") ||
                          line.toLowerCase().contains("unusual"))
            .forEach(anomalies::add);
        return anomalies;
    }

    private List<Prediction> parsePredictions(String predictionText) {
        List<Prediction> predictions = new ArrayList<>();

        // Simple parsing (in production, use structured output)
        String[] lines = predictionText.split("\n");
        for (String line : lines) {
            String lower = line.toLowerCase();
            if (lower.contains("failure") || lower.contains("issue")) {
                predictions.add(Prediction.builder()
                    .type("FAILURE_RISK")
                    .description(line)
                    .probability(0.5)
                    .timeframe("NEAR_TERM")
                    .build());
            }
        }

        return predictions;
    }

    private String calculateRiskLevel(List<Prediction> predictions) {
        if (predictions.isEmpty()) return "LOW";
        double avgProbability = predictions.stream()
            .mapToDouble(Prediction::getProbability)
            .average()
            .orElse(0.0);

        if (avgProbability > 0.7) return "HIGH";
        if (avgProbability > 0.4) return "MEDIUM";
        return "LOW";
    }

    private String formatRecentMetrics(List<HealthCheck> healthChecks) {
        if (healthChecks.isEmpty()) return "No metrics yet";

        int recentCount = Math.min(5, healthChecks.size());
        StringBuilder sb = new StringBuilder();
        for (int i = healthChecks.size() - recentCount; i < healthChecks.size(); i++) {
            HealthCheck hc = healthChecks.get(i);
            sb.append(String.format("CPU: %.1f%%, Memory: %.1f%%, Errors: %.4f\n",
                hc.getCpuUsage(), hc.getMemoryUsage(), hc.getErrorRate()));
        }
        return sb.toString();
    }

    // Data structures
    @Data
    @Builder
    private static class ExecutionMonitor {
        private String executionId;
        private Instant startTime;
        private Instant endTime;
        private String status;
        private List<Metric> metrics;
        private List<HealthCheck> healthChecks;
        private List<Prediction> predictions;
    }

    @Data
    @Builder
    private static class HealthCheck {
        private Instant timestamp;
        private double cpuUsage;
        private double memoryUsage;
        private double diskUsage;
        private double networkLatency;
        private double errorRate;
        private double responseTime;
    }

    @Data
    @Builder
    private static class HealthAnalysis {
        private String status;
        private List<String> issues;
        private List<String> recommendations;
        private boolean interventionNeeded;
    }

    @Data
    @Builder
    private static class TrendAnalysis {
        private String trend;
        private List<String> patterns;
        private List<String> anomalies;
        private String analysis;
    }

    @Data
    @Builder
    private static class Prediction {
        private String type;
        private String description;
        private double probability;
        private String timeframe;
    }

    @Data
    @Builder
    private static class Metric {
        private String name;
        private double value;
        private Instant timestamp;
    }
}
