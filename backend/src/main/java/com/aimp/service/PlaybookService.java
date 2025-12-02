package com.aimp.service;

import com.aimp.agent.core.AgentRequest;
import com.aimp.agent.core.AgentResponse;
import com.aimp.agent.specialized.PlaybookGenerationAgent;
import com.aimp.agent.specialized.ValidationAgent;
import com.aimp.domain.model.Playbook;
import com.aimp.domain.repository.PlaybookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service for managing playbooks with AI-powered generation and validation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PlaybookService {

    private final PlaybookRepository playbookRepository;
    private final PlaybookGenerationAgent generationAgent;
    private final ValidationAgent validationAgent;
    private final AuditService auditService;

    /**
     * Get all playbooks
     */
    public List<Playbook> getAllPlaybooks() {
        log.debug("Fetching all playbooks");
        return playbookRepository.findAll();
    }

    /**
     * Get playbook by ID
     */
    public Playbook getPlaybookById(Long id) {
        log.debug("Fetching playbook by id: {}", id);
        return playbookRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Playbook not found with id: " + id));
    }

    /**
     * Get playbooks by status
     */
    public List<Playbook> getPlaybooksByStatus(Playbook.PlaybookStatus status) {
        log.debug("Fetching playbooks by status: {}", status);
        return playbookRepository.findByStatus(status);
    }

    /**
     * Get playbooks by type
     */
    public List<Playbook> getPlaybooksByType(Playbook.PlaybookType type) {
        log.debug("Fetching playbooks by type: {}", type);
        return playbookRepository.findByPlaybookType(type);
    }

    /**
     * Get published playbooks
     */
    public List<Playbook> getPublishedPlaybooks() {
        log.debug("Fetching published playbooks");
        return playbookRepository.findByStatus(Playbook.PlaybookStatus.PUBLISHED);
    }

    /**
     * Create playbook manually
     */
    @Transactional
    public Playbook createPlaybook(Playbook playbook) {
        log.info("Creating playbook: {}", playbook.getName());

        playbook.setStatus(Playbook.PlaybookStatus.DRAFT);
        playbook.setAiGenerated(false);

        Playbook saved = playbookRepository.save(playbook);
        auditService.logAction("PLAYBOOK_CREATED", "Playbook", saved.getId().toString(),
            "Created playbook: " + saved.getName());

        return saved;
    }

    /**
     * Generate playbook using AI
     */
    public Mono<Playbook> generatePlaybook(String description, Map<String, Object> parameters) {
        log.info("Generating playbook using AI: {}", description);

        // Create agent request for playbook generation
        AgentRequest request = AgentRequest.builder()
            .taskType("GENERATE_PLAYBOOK")
            .description(description)
            .parameters(parameters != null ? parameters : new HashMap<>())
            .build();

        return generationAgent.execute(request)
            .flatMap(response -> {
                if (response.isSuccess()) {
                    // Extract generated playbook from response
                    String content = (String) response.getData().get("playbook_content");
                    String type = (String) response.getData().get("playbook_type");
                    String platform = (String) response.getData().get("platform");

                    // Create playbook entity
                    Playbook playbook = Playbook.builder()
                        .name(extractPlaybookName(description))
                        .description(description)
                        .content(content)
                        .playbookType(Playbook.PlaybookType.valueOf(type))
                        .status(Playbook.PlaybookStatus.DRAFT)
                        .aiGenerated(true)
                        .build();

                    // Save to database
                    Playbook saved = playbookRepository.save(playbook);
                    auditService.logAction("PLAYBOOK_GENERATED", "Playbook", saved.getId().toString(),
                        "AI-generated playbook: " + saved.getName());

                    return Mono.just(saved);
                } else {
                    return Mono.error(new RuntimeException("Playbook generation failed: " + response.getMessage()));
                }
            });
    }

    /**
     * Validate playbook using AI
     */
    public Mono<Map<String, Object>> validatePlaybook(Long playbookId) {
        log.info("Validating playbook: {}", playbookId);

        Playbook playbook = getPlaybookById(playbookId);

        // Create validation request
        AgentRequest request = AgentRequest.builder()
            .taskType("VALIDATE_PLAYBOOK")
            .description("Validate playbook: " + playbook.getName())
            .build();

        request.addParameter("content", playbook.getContent());
        request.addParameter("type", playbook.getPlaybookType().name());

        return validationAgent.execute(request)
            .map(response -> {
                boolean valid = response.isSuccess() && (Boolean) response.getData().getOrDefault("valid", false);

                // Update playbook status
                if (valid) {
                    playbook.setStatus(Playbook.PlaybookStatus.VALIDATED);
                    playbook.setValidationStatus("PASSED");
                } else {
                    playbook.setStatus(Playbook.PlaybookStatus.FAILED_VALIDATION);
                    playbook.setValidationStatus("FAILED");
                    @SuppressWarnings("unchecked")
                    List<Object> issues = (List<Object>) response.getData().get("issues");
                    playbook.setValidationErrors(issues != null ? issues.toString() : "Validation failed");
                }

                playbookRepository.save(playbook);
                auditService.logAction("PLAYBOOK_VALIDATED", "Playbook", playbookId.toString(),
                    "Validation result: " + playbook.getValidationStatus());

                return response.getData();
            });
    }

    /**
     * Publish playbook
     */
    @Transactional
    public Playbook publishPlaybook(Long playbookId) {
        log.info("Publishing playbook: {}", playbookId);

        Playbook playbook = getPlaybookById(playbookId);

        if (playbook.getStatus() != Playbook.PlaybookStatus.VALIDATED) {
            throw new RuntimeException("Playbook must be validated before publishing");
        }

        playbook.setStatus(Playbook.PlaybookStatus.PUBLISHED);
        Playbook saved = playbookRepository.save(playbook);

        auditService.logAction("PLAYBOOK_PUBLISHED", "Playbook", playbookId.toString(),
            "Published playbook: " + playbook.getName());

        return saved;
    }

    /**
     * Update playbook
     */
    @Transactional
    public Playbook updatePlaybook(Long playbookId, Playbook updatedPlaybook) {
        log.info("Updating playbook: {}", playbookId);

        Playbook existing = getPlaybookById(playbookId);

        // Update fields
        if (updatedPlaybook.getName() != null) {
            existing.setName(updatedPlaybook.getName());
        }
        if (updatedPlaybook.getDescription() != null) {
            existing.setDescription(updatedPlaybook.getDescription());
        }
        if (updatedPlaybook.getContent() != null) {
            existing.setContent(updatedPlaybook.getContent());
            // Reset validation status when content changes
            existing.setStatus(Playbook.PlaybookStatus.DRAFT);
            existing.setValidationStatus(null);
        }
        if (updatedPlaybook.getCategory() != null) {
            existing.setCategory(updatedPlaybook.getCategory());
        }
        if (updatedPlaybook.getTags() != null) {
            existing.setTags(updatedPlaybook.getTags());
        }

        Playbook saved = playbookRepository.save(existing);
        auditService.logAction("PLAYBOOK_UPDATED", "Playbook", playbookId.toString(),
            "Updated playbook: " + existing.getName());

        return saved;
    }

    /**
     * Delete playbook
     */
    @Transactional
    public void deletePlaybook(Long playbookId) {
        log.info("Deleting playbook: {}", playbookId);

        Playbook playbook = getPlaybookById(playbookId);

        // Don't allow deletion of published playbooks
        if (playbook.getStatus() == Playbook.PlaybookStatus.PUBLISHED) {
            throw new RuntimeException("Cannot delete published playbook. Deprecate it instead.");
        }

        playbookRepository.deleteById(playbookId);
        auditService.logAction("PLAYBOOK_DELETED", "Playbook", playbookId.toString(),
            "Deleted playbook: " + playbook.getName());
    }

    /**
     * Deprecate playbook
     */
    @Transactional
    public Playbook deprecatePlaybook(Long playbookId) {
        log.info("Deprecating playbook: {}", playbookId);

        Playbook playbook = getPlaybookById(playbookId);
        playbook.setStatus(Playbook.PlaybookStatus.DEPRECATED);

        Playbook saved = playbookRepository.save(playbook);
        auditService.logAction("PLAYBOOK_DEPRECATED", "Playbook", playbookId.toString(),
            "Deprecated playbook: " + playbook.getName());

        return saved;
    }

    /**
     * Search playbooks by tags
     */
    public List<Playbook> searchByTags(String tag) {
        log.debug("Searching playbooks by tag: {}", tag);
        return playbookRepository.findByTagsContaining(tag);
    }

    /**
     * Get AI-generated playbooks
     */
    public List<Playbook> getAiGeneratedPlaybooks() {
        log.debug("Fetching AI-generated playbooks");
        return playbookRepository.findAiGeneratedPlaybooks();
    }

    /**
     * Clone playbook
     */
    @Transactional
    public Playbook clonePlaybook(Long playbookId, String newName) {
        log.info("Cloning playbook: {} to {}", playbookId, newName);

        Playbook original = getPlaybookById(playbookId);

        Playbook clone = Playbook.builder()
            .name(newName)
            .description("Cloned from: " + original.getName())
            .content(original.getContent())
            .playbookType(original.getPlaybookType())
            .category(original.getCategory())
            .platform(original.getPlatform())
            .tags(original.getTags())
            .status(Playbook.PlaybookStatus.DRAFT)
            .aiGenerated(false)
            .build();

        Playbook saved = playbookRepository.save(clone);
        auditService.logAction("PLAYBOOK_CLONED", "Playbook", saved.getId().toString(),
            "Cloned from playbook ID: " + playbookId);

        return saved;
    }

    /**
     * Get playbook statistics
     */
    public Map<String, Object> getPlaybookStatistics() {
        log.debug("Calculating playbook statistics");

        long total = playbookRepository.count();
        long published = playbookRepository.findByStatus(Playbook.PlaybookStatus.PUBLISHED).size();
        long draft = playbookRepository.findByStatus(Playbook.PlaybookStatus.DRAFT).size();
        long validated = playbookRepository.findByStatus(Playbook.PlaybookStatus.VALIDATED).size();
        long aiGenerated = playbookRepository.findAiGeneratedPlaybooks().size();

        Map<String, Object> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("published", published);
        stats.put("draft", draft);
        stats.put("validated", validated);
        stats.put("ai_generated", aiGenerated);
        stats.put("ai_percentage", total > 0 ? (double) aiGenerated / total * 100 : 0);

        return stats;
    }

    // Helper methods
    private String extractPlaybookName(String description) {
        // Extract a name from the description (first 50 chars)
        String name = description.length() > 50
            ? description.substring(0, 50) + "..."
            : description;

        // Remove special characters
        name = name.replaceAll("[^a-zA-Z0-9\\s-]", "");

        return name.trim();
    }
}
