package com.aimp.agent.core;

/**
 * Enum defining the capabilities of different agents
 */
public enum AgentCapability {
    ORCHESTRATION,      // Supervisor agent - orchestrates other agents
    PLANNING,           // Planning agent - creates execution plans
    EXECUTION,          // Execution agent - executes tasks
    PLAYBOOK_GENERATION, // Generates playbooks using LLM
    VALIDATION,         // Validates playbooks and configurations
    MONITORING,         // Monitors executions and system health
    REASONING,          // General reasoning and decision-making
    CODE_GENERATION     // Generates code/scripts
}
