package com.aimp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main application class for AI-Powered Infrastructure Management Platform (AIMP)
 *
 * This platform provides:
 * - AI-powered infrastructure automation
 * - Multi-agent orchestration
 * - Playbook generation using LLMs
 * - Cross-platform execution (Linux/Windows)
 * - Enterprise-grade governance and compliance
 *
 * @author AIMP Team
 * @version 1.0.0
 */
@SpringBootApplication(exclude = {
    org.springframework.boot.autoconfigure.r2dbc.R2dbcAutoConfiguration.class,
    org.springframework.boot.autoconfigure.data.r2dbc.R2dbcDataAutoConfiguration.class,
    org.springframework.boot.autoconfigure.data.r2dbc.R2dbcRepositoriesAutoConfiguration.class
})
@EnableCaching
@EnableAsync
@EnableScheduling
@EnableJpaAuditing
@EnableJpaRepositories(basePackages = "com.aimp.domain.repository")
public class AimpApplication {

    public static void main(String[] args) {
        SpringApplication.run(AimpApplication.class, args);
        printBanner();
    }

    private static void printBanner() {
        System.out.println("""

            ╔═══════════════════════════════════════════════════════════════╗
            ║                                                               ║
            ║   AI-Powered Infrastructure Management Platform (AIMP)       ║
            ║                                                               ║
            ║   Version: 1.0.0                                              ║
            ║   Powered by: Spring Boot 3.2 + Spring AI + Ollama          ║
            ║   AI Models: Llama3.1, Mistral, DeepSeek-R1                 ║
            ║                                                               ║
            ║   Features:                                                   ║
            ║   - Multi-Agent Orchestration                                ║
            ║   - LLM-Powered Playbook Generation                          ║
            ║   - Infrastructure as Code                                   ║
            ║   - Enterprise Governance & Compliance                       ║
            ║   - Real-time Monitoring & Analytics                         ║
            ║                                                               ║
            ╚═══════════════════════════════════════════════════════════════╝

            Application is starting...
            """);
    }
}
