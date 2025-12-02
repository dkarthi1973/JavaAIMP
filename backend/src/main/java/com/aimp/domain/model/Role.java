package com.aimp.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * Role entity for RBAC (Role-Based Access Control)
 */
@Entity
@Table(name = "roles")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role extends BaseEntity {

    @NotBlank(message = "Role name is required")
    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String permissions; // JSON array of permissions

    /**
     * Check if role has specific permission
     */
    public boolean hasPermission(String permission) {
        if (permissions == null) {
            return false;
        }
        // Simple check for wildcard or specific permission
        return permissions.contains("\"*\"") || permissions.contains("\"" + permission + "\"");
    }
}
