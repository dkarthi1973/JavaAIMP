package com.aimp.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * DTO for playbook generation request
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlaybookGenerationRequest {

    @NotBlank(message = "Description is required")
    private String description;

    private String playbookType; // ANSIBLE, TERRAFORM, POWERSHELL

    private String platform; // LINUX, WINDOWS, BOTH

    private String action; // INSTALL, CONFIGURE, RESTART, etc.

    private String targetService;

    private Map<String, Object> variables;

    private Map<String, Object> additionalParameters;
}
