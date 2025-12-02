package com.aimp.agent.specialized;

import com.aimp.agent.core.*;
import com.aimp.agent.orchestration.AgentCommunicator;
import com.aimp.agent.orchestration.ModelContextManager;
import com.aimp.domain.model.Playbook;
import com.aimp.domain.repository.PlaybookRepository;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Playbook Generation Agent - Generates Ansible/Terraform/PowerShell playbooks using Agentic RAG
 * Implements Retrieval-Augmented Generation pattern with vector store
 */
@Slf4j
@Component
public class PlaybookGenerationAgent extends BaseAgent {

    private final PlaybookRepository playbookRepository;

    public PlaybookGenerationAgent(
        @Qualifier("mistralChatClient") ChatClient chatClient, // Mistral for code generation
        AgentCommunicator communicator,
        ModelContextManager contextManager,
        PlaybookRepository playbookRepository
    ) {
        super(chatClient, communicator, contextManager);
        this.playbookRepository = playbookRepository;
    }

    @Override
    public String getName() {
        return "PlaybookGenerationAgent";
    }

    @Override
    public AgentCapability getCapability() {
        return AgentCapability.PLAYBOOK_GENERATION;
    }

    @Override
    public Mono<AgentResponse> execute(AgentRequest request) {
        logAction("Generating playbook for: " + request.getDescription());
        setStatus(AgentStatus.BUSY);

        return parseRequirements(request)
            .flatMap(this::retrieveRelevantExamples)  // RAG: Retrieve
            .flatMap(context -> generatePlaybook(request, context))  // RAG: Generate
            .flatMap(this::refinePlaybook)
            .map(playbook -> createSuccessResponse(request, playbook))
            .doOnSuccess(response -> setStatus(AgentStatus.IDLE))
            .onErrorResume(error -> {
                setStatus(AgentStatus.ERROR);
                logError("Playbook generation failed", (Exception) error);
                return Mono.just(AgentResponse.error(
                    "Generation failed: " + error.getMessage(),
                    error.toString()
                ));
            });
    }

    /**
     * Parse requirements from the request
     */
    private Mono<PlaybookRequirements> parseRequirements(AgentRequest request) {
        String description = request.getDescription();
        Map<String, Object> params = request.getParameters();

        String prompt = String.format("""
            Analyze this playbook requirement:

            Description: %s
            Parameters: %s

            Extract:
            1. Playbook type (Ansible, Terraform, PowerShell)
            2. Target platform (Linux, Windows, Both)
            3. Primary action (install, configure, restart, deploy, etc.)
            4. Target software/service
            5. Special requirements or constraints

            Provide structured analysis.
            """,
            description,
            params
        );

        return think(prompt)
            .map(response -> PlaybookRequirements.builder()
                .description(description)
                .playbookType(extractPlaybookType(response, params))
                .platform(extractPlatform(response, params))
                .action(extractAction(response))
                .targetService(extractTargetService(response))
                .requirements(extractRequirementsList(response))
                .variables(extractVariables(params))
                .build());
    }

    /**
     * Retrieve relevant example playbooks from repository (RAG - Retrieval step)
     * In production, this would use vector embeddings for semantic search
     */
    private Mono<GenerationContext> retrieveRelevantExamples(PlaybookRequirements requirements) {
        logAction("Retrieving similar playbooks for: " + requirements.getTargetService());

        return Mono.fromCallable(() -> {
            // Search for similar playbooks
            List<Playbook> examples = new ArrayList<>();

            // Search by type
            List<Playbook> byType = playbookRepository.findByPlaybookType(
                Playbook.PlaybookType.valueOf(requirements.getPlaybookType())
            );
            examples.addAll(byType.stream().limit(3).toList());

            // Get published playbooks as references
            List<Playbook> published = playbookRepository.findByStatus(Playbook.PlaybookStatus.PUBLISHED);
            examples.addAll(published.stream().limit(2).toList());

            logAction("Found " + examples.size() + " relevant examples");

            return GenerationContext.builder()
                .requirements(requirements)
                .examples(examples)
                .bestPractices(getBestPractices(requirements.getPlaybookType()))
                .templateStructure(getTemplateStructure(requirements.getPlaybookType()))
                .build();
        });
    }

    /**
     * Generate playbook content using LLM with retrieved context (RAG - Generation step)
     */
    private Mono<GeneratedPlaybook> generatePlaybook(AgentRequest request, GenerationContext context) {
        logAction("Generating " + context.getRequirements().getPlaybookType() + " playbook");

        String systemPrompt = String.format("""
            You are an expert in writing %s playbooks.
            You follow best practices and write secure, efficient, and maintainable code.

            Best Practices:
            %s
            """,
            context.getRequirements().getPlaybookType(),
            context.getBestPractices()
        );

        String userPrompt = String.format("""
            Generate a %s playbook based on these requirements:

            Description: %s
            Platform: %s
            Action: %s
            Target Service: %s
            Requirements: %s
            Variables: %s

            Template Structure:
            %s

            Similar Examples:
            %s

            IMPORTANT:
            1. Follow the standard structure for %s
            2. Include proper error handling
            3. Use variables instead of hardcoded values
            4. Add comments for clarity
            5. Implement idempotency
            6. Include pre-checks and post-validation
            7. NO hardcoded credentials

            Generate the complete playbook content.
            """,
            context.getRequirements().getPlaybookType(),
            context.getRequirements().getDescription(),
            context.getRequirements().getPlatform(),
            context.getRequirements().getAction(),
            context.getRequirements().getTargetService(),
            context.getRequirements().getRequirements(),
            context.getRequirements().getVariables(),
            context.getTemplateStructure(),
            formatExamples(context.getExamples()),
            context.getRequirements().getPlaybookType()
        );

        return thinkWithContext(systemPrompt, userPrompt)
            .map(content -> GeneratedPlaybook.builder()
                .content(content)
                .playbookType(context.getRequirements().getPlaybookType())
                .platform(context.getRequirements().getPlatform())
                .description(context.getRequirements().getDescription())
                .aiGenerated(true)
                .generationPrompt(request.getDescription())
                .build());
    }

    /**
     * Refine the generated playbook
     */
    private Mono<GeneratedPlaybook> refinePlaybook(GeneratedPlaybook playbook) {
        logAction("Refining generated playbook");

        String prompt = String.format("""
            Review and refine this %s playbook:

            %s

            Check for:
            1. Syntax correctness
            2. Security issues (hardcoded credentials, unsafe commands)
            3. Best practices compliance
            4. Error handling completeness
            5. Code optimization opportunities

            Provide the refined version or confirm if it's good as is.
            """,
            playbook.getPlaybookType(),
            playbook.getContent()
        );

        return think(prompt)
            .map(refinedContent -> {
                // If LLM suggests improvements, use them
                if (!refinedContent.toLowerCase().contains("good as is")) {
                    playbook.setContent(refinedContent);
                    playbook.setRefined(true);
                }
                return playbook;
            });
    }

    /**
     * Create success response with generated playbook
     */
    private AgentResponse createSuccessResponse(AgentRequest request, GeneratedPlaybook playbook) {
        Map<String, Object> data = new HashMap<>();
        data.put("playbook_content", playbook.getContent());
        data.put("playbook_type", playbook.getPlaybookType());
        data.put("platform", playbook.getPlatform());
        data.put("ai_generated", playbook.isAiGenerated());
        data.put("refined", playbook.isRefined());
        data.put("estimated_lines", playbook.getContent().split("\n").length);

        return AgentResponse.builder()
            .requestId(request.getId())
            .agentName(getName())
            .success(true)
            .message("Playbook generated successfully")
            .data(data)
            .build();
    }

    // Helper methods
    private String extractPlaybookType(String response, Map<String, Object> params) {
        if (params.containsKey("playbookType")) {
            return params.get("playbookType").toString().toUpperCase();
        }
        if (response.toLowerCase().contains("terraform")) return "TERRAFORM";
        if (response.toLowerCase().contains("powershell")) return "POWERSHELL";
        return "ANSIBLE"; // Default
    }

    private String extractPlatform(String response, Map<String, Object> params) {
        if (params.containsKey("platform")) {
            return params.get("platform").toString().toUpperCase();
        }
        if (response.toLowerCase().contains("windows")) return "WINDOWS";
        if (response.toLowerCase().contains("linux")) return "LINUX";
        return "LINUX"; // Default
    }

    private String extractAction(String response) {
        String lower = response.toLowerCase();
        if (lower.contains("install")) return "INSTALL";
        if (lower.contains("configure")) return "CONFIGURE";
        if (lower.contains("restart") || lower.contains("start")) return "RESTART";
        if (lower.contains("stop")) return "STOP";
        if (lower.contains("deploy")) return "DEPLOY";
        if (lower.contains("upgrade") || lower.contains("update")) return "UPGRADE";
        return "CONFIGURE";
    }

    private String extractTargetService(String response) {
        String lower = response.toLowerCase();
        if (lower.contains("tomcat")) return "Tomcat";
        if (lower.contains("apache")) return "Apache";
        if (lower.contains("nginx")) return "Nginx";
        if (lower.contains("weblogic")) return "WebLogic";
        return "Service";
    }

    private List<String> extractRequirementsList(String response) {
        List<String> reqs = new ArrayList<>();
        response.lines()
            .filter(line -> line.toLowerCase().contains("requirement"))
            .forEach(reqs::add);
        return reqs;
    }

    private Map<String, Object> extractVariables(Map<String, Object> params) {
        Map<String, Object> vars = new HashMap<>();
        params.forEach((key, value) -> {
            if (key.startsWith("var_")) {
                vars.put(key.substring(4), value);
            }
        });
        return vars;
    }

    private String getBestPractices(String playbookType) {
        return switch (playbookType) {
            case "ANSIBLE" -> """
                - Use YAML syntax correctly
                - Implement idempotency
                - Use variables and facts
                - Include handlers for services
                - Add proper error handling with blocks
                - Use tags for selective execution
                - Never hardcode credentials
                """;
            case "TERRAFORM" -> """
                - Use proper resource naming
                - Implement remote state
                - Use variables and outputs
                - Add resource dependencies
                - Include provider version constraints
                - Use data sources appropriately
                """;
            case "POWERSHELL" -> """
                - Use proper error handling (try/catch)
                - Implement parameter validation
                - Use cmdlet-approved verbs
                - Add verbose and debug output
                - Include WhatIf support
                - Follow naming conventions
                """;
            default -> "Follow general best practices for automation";
        };
    }

    private String getTemplateStructure(String playbookType) {
        return switch (playbookType) {
            case "ANSIBLE" -> """
                ---
                - name: Playbook Name
                  hosts: target_hosts
                  become: yes
                  vars:
                    # Variables here
                  tasks:
                    # Tasks here
                  handlers:
                    # Handlers here
                """;
            case "TERRAFORM" -> """
                terraform {
                  required_version = ">= 1.0"
                  required_providers {
                    # Providers
                  }
                }

                variable "name" {
                  # Variables
                }

                resource "type" "name" {
                  # Resources
                }

                output "name" {
                  # Outputs
                }
                """;
            case "POWERSHELL" -> """
                [CmdletBinding(SupportsShouldProcess=$true)]
                param(
                    # Parameters
                )

                try {
                    # Main logic
                }
                catch {
                    # Error handling
                }
                """;
            default -> "# Standard structure";
        };
    }

    private String formatExamples(List<Playbook> examples) {
        if (examples.isEmpty()) {
            return "No examples available";
        }

        StringBuilder sb = new StringBuilder();
        int count = 1;
        for (Playbook example : examples) {
            sb.append(String.format("""
                Example %d: %s
                %s

                """,
                count++,
                example.getName(),
                example.getContent().substring(0, Math.min(500, example.getContent().length()))
            ));
        }
        return sb.toString();
    }

    // Data structures
    @Data
    @Builder
    private static class PlaybookRequirements {
        private String description;
        private String playbookType;
        private String platform;
        private String action;
        private String targetService;
        private List<String> requirements;
        private Map<String, Object> variables;
    }

    @Data
    @Builder
    private static class GenerationContext {
        private PlaybookRequirements requirements;
        private List<Playbook> examples;
        private String bestPractices;
        private String templateStructure;
    }

    @Data
    @Builder
    private static class GeneratedPlaybook {
        private String content;
        private String playbookType;
        private String platform;
        private String description;
        private boolean aiGenerated;
        private String generationPrompt;
        private boolean refined;
    }
}
