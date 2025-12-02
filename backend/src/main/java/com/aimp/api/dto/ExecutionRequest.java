package com.aimp.api.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * DTO for execution request
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExecutionRequest {

    @NotNull(message = "Playbook ID is required")
    private Long playbookId;

    @NotEmpty(message = "At least one target server is required")
    private List<Long> targetServerIds;

    private Map<String, Object> variables;

    private Boolean requireApproval;

    private String description;
}
