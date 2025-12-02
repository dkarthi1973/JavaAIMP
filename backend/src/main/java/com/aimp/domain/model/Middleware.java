package com.aimp.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * Middleware entity representing installed middleware products on servers
 * Examples: Tomcat, Apache, WebLogic, Nginx, etc.
 */
@Entity
@Table(name = "middleware")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Middleware extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "server_id", nullable = false)
    private Server server;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 100)
    private MiddlewareType type;

    @NotBlank(message = "Middleware name is required")
    @Column(nullable = false)
    private String name;

    @Column(length = 50)
    private String version;

    @Column(name = "install_path", length = 500)
    private String installPath;

    @Column
    private Integer port;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    @Builder.Default
    private MiddlewareStatus status = MiddlewareStatus.RUNNING;

    @Column(columnDefinition = "TEXT")
    private String configuration; // JSON configuration

    /**
     * Middleware type enum
     */
    public enum MiddlewareType {
        TOMCAT,
        APACHE,
        WEBLOGIC,
        NGINX,
        JBOSS,
        WILDFLY,
        IIS,
        NODEJS,
        REDIS,
        MONGODB,
        POSTGRESQL,
        MYSQL,
        OTHER
    }

    /**
     * Middleware status enum
     */
    public enum MiddlewareStatus {
        RUNNING,
        STOPPED,
        FAILED,
        UNKNOWN
    }
}
