package com.aimp.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Server entity representing infrastructure inventory
 * Supports both Linux and Windows servers
 */
@Entity
@Table(name = "servers", indexes = {
    @Index(name = "idx_servers_status", columnList = "status"),
    @Index(name = "idx_servers_platform", columnList = "platform"),
    @Index(name = "idx_servers_environment", columnList = "environment")
})
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Server extends BaseEntity {

    @NotBlank(message = "Hostname is required")
    @Column(nullable = false, unique = true)
    private String hostname;

    @NotBlank(message = "IP address is required")
    @Column(name = "ip_address", nullable = false, length = 45)
    private String ipAddress;

    @Column(name = "operating_system", length = 100)
    private String operatingSystem;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Platform platform;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    @Builder.Default
    private ServerStatus status = ServerStatus.ACTIVE;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private Environment environment;

    @Column(length = 100)
    private String datacenter;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 1000)
    private String tags; // JSON array

    @Column(columnDefinition = "TEXT")
    private String metadata; // JSON metadata

    @OneToMany(mappedBy = "server", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Middleware> middlewareList = new ArrayList<>();

    /**
     * Platform enum
     */
    public enum Platform {
        LINUX,
        WINDOWS,
        BOTH
    }

    /**
     * Server status enum
     */
    public enum ServerStatus {
        ACTIVE,
        INACTIVE,
        MAINTENANCE,
        UNREACHABLE,
        DECOMMISSIONED
    }

    /**
     * Environment enum
     */
    public enum Environment {
        DEV,
        QA,
        UAT,
        PROD,
        DR
    }
}
