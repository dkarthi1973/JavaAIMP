# AIMP Multi-Agent System Architecture Guide

## Table of Contents
1. [Overview](#overview)
2. [Agent Architecture](#agent-architecture)
3. [Execution Flow (End-to-End)](#execution-flow-end-to-end)
4. [Sequential vs Parallel Execution](#sequential-vs-parallel-execution)
5. [Technical Components](#technical-components)
6. [Agent Capabilities](#agent-capabilities)
7. [Communication Patterns](#communication-patterns)

---

## Overview

AIMP implements a **Hierarchical Multi-Agent System** with the following characteristics:

- **Architecture Pattern**: Supervisor-Worker (Hierarchical Agent Teams)
- **AI Integration**: Multiple LLM models via Ollama (Llama 3.1, Mistral, DeepSeek-R1)
- **Execution Mode**: **Hybrid - Sequential Coordination with Potential for Parallel Execution**
- **Communication**: Agent-to-Agent (A2A) messaging via AgentCommunicator
- **Context Management**: Model Context Protocol (MCP) implementation

---

## Agent Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    User Request (Frontend)                   │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│              AgentOrchestrationService                       │
│  (Entry point - receives user requests)                      │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
         ┌───────────────────────────────┐
         │      SUPERVISOR AGENT         │
         │  (Llama 3.1 - Orchestrator)   │
         │                               │
         │  Responsibilities:            │
         │  • Analyze requests           │
         │  • Create execution plans     │
         │  • Delegate to workers        │
         │  • Aggregate results          │
         └───────────┬───────────────────┘
                     │
                     │ Delegates to →
                     │
      ┌──────────────┼──────────────┬─────────────┬─────────────┐
      │              │              │             │             │
      ▼              ▼              ▼             ▼             ▼
┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐
│ PLANNING │  │EXECUTION │  │ PLAYBOOK │  │VALIDATION│  │MONITORING│
│  AGENT   │  │  AGENT   │  │GENERATION│  │  AGENT   │  │  AGENT   │
│          │  │          │  │  AGENT   │  │          │  │          │
│DeepSeek  │  │  Llama   │  │ Mistral  │  │  Llama   │  │  Llama   │
│   R1     │  │   3.1    │  │          │  │   3.1    │  │   3.1    │
└──────────┘  └──────────┘  └──────────┘  └──────────┘  └──────────┘
```

---

## Execution Flow (End-to-End)

### Complete Request Processing Flow

```
┌─────────────────────────────────────────────────────────────────────┐
│                         USER REQUEST                                 │
│   "Generate a playbook to deploy Nginx with SSL on Ubuntu"         │
└────────────────────────────┬────────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────────┐
│ STEP 1: AgentOrchestrationService.processRequest()                  │
│ • Creates AgentRequest object                                        │
│ • Sets taskType = "USER_REQUEST"                                    │
│ • Adds audit log entry                                              │
│ • Routes to SupervisorAgent                                         │
└────────────────────────────┬────────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────────┐
│ STEP 2: SupervisorAgent.execute() - Task Analysis                   │
│ • Sets status to BUSY                                               │
│ • Calls analyzeRequest()                                            │
│ • LLM analyzes: objective, complexity, required capabilities        │
│ • Returns TaskAnalysis object                                       │
│   - Objective: "Deploy Nginx with SSL"                              │
│   - Complexity: MEDIUM                                              │
│   - Required capabilities: [PLANNING, PLAYBOOK_GENERATION,          │
│                             VALIDATION]                             │
└────────────────────────────┬────────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────────┐
│ STEP 3: SupervisorAgent - Create Execution Plan                     │
│ • Calls createExecutionPlan()                                        │
│ • LLM creates structured plan with steps:                           │
│                                                                      │
│   ExecutionPlan {                                                   │
│     steps: [                                                        │
│       Step 1: "Plan playbook structure"                            │
│                → PlanningAgent (PLANNING capability)                │
│                                                                      │
│       Step 2: "Generate playbook content"                          │
│                → PlaybookGenerationAgent (PLAYBOOK_GENERATION)      │
│                                                                      │
│       Step 3: "Validate playbook"                                  │
│                → ValidationAgent (VALIDATION capability)            │
│     ]                                                               │
│   }                                                                 │
└────────────────────────────┬────────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────────┐
│ STEP 4: SupervisorAgent - Delegate to Workers (SEQUENTIAL)          │
│ • Calls delegateToWorkers()                                         │
│ • Uses Flux.fromIterable() to process steps                         │
│ • For each step:                                                    │
│   1. Find agent with required capability                           │
│   2. Call agent.execute(request)                                   │
│   3. Wait for response (Mono)                                      │
│   4. Log completion                                                │
│                                                                      │
│ Current Implementation: SEQUENTIAL EXECUTION                        │
│ (Uses flatMap() which processes one step at a time)                │
└────────────────────────────┬────────────────────────────────────────┘
                             │
                 ┌───────────┴───────────┬─────────────┐
                 │                       │             │
                 ▼                       ▼             ▼
    ┌────────────────────┐  ┌────────────────────┐  ┌────────────────────┐
    │ STEP 5a: Planning  │  │ STEP 5b: Playbook  │  │ STEP 5c: Validation│
    │ Agent Execute      │  │ Generation Execute │  │ Agent Execute      │
    │                    │  │                    │  │                    │
    │ • Receive request  │  │ • Parse requirements│  │ • Receive playbook │
    │ • Think (LLM)      │  │ • RAG: Retrieve    │  │ • Validate syntax  │
    │ • Create plan      │  │   examples from DB │  │ • Check security   │
    │ • Return response  │  │ • RAG: Generate    │  │ • Verify structure │
    │                    │  │   with LLM         │  │ • Return validation│
    │ Status: COMPLETED  │  │ • Refine content   │  │   result           │
    │                    │  │ • Return playbook  │  │                    │
    │                    │  │                    │  │ Status: COMPLETED  │
    │                    │  │ Status: COMPLETED  │  │                    │
    └────────────────────┘  └────────────────────┘  └────────────────────┘
                 │                       │             │
                 └───────────┬───────────┴─────────────┘
                             ▼
┌─────────────────────────────────────────────────────────────────────┐
│ STEP 6: SupervisorAgent - Aggregate Results                         │
│ • Calls aggregateResults()                                          │
│ • Collects responses from all worker agents                         │
│ • Checks success status of each step                               │
│ • Creates final response:                                           │
│   {                                                                 │
│     success: true,                                                  │
│     message: "All tasks completed successfully",                   │
│     data: {                                                         │
│       total_steps: 3,                                              │
│       successful_steps: 3,                                         │
│       failed_steps: 0,                                             │
│       step_results: [...]                                          │
│     }                                                               │
│   }                                                                 │
│ • Sets SupervisorAgent status back to IDLE                         │
└────────────────────────────┬────────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────────┐
│ STEP 7: Return to AgentOrchestrationService                         │
│ • Receives final AgentResponse                                      │
│ • Logs audit trail (AGENT_REQUEST_COMPLETED)                       │
│ • Returns Mono<AgentResponse> to caller                            │
└────────────────────────────┬────────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────────┐
│ STEP 8: Return to Frontend                                          │
│ • AgentController returns response                                  │
│ • Frontend displays generated playbook                              │
│ • User can review, edit, and save                                   │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Sequential vs Parallel Execution

### Current Implementation: **SEQUENTIAL**

```java
// SupervisorAgent.delegateToWorkers()
private Mono<List<AgentResponse>> delegateToWorkers(ExecutionPlan plan) {
    return Flux.fromIterable(plan.getSteps())
        .flatMap(step -> {  // ← flatMap processes ONE step at a time (SEQUENTIAL)
            Agent agent = findCapableAgent(step.getRequiredCapability());
            return agent.execute(step.toAgentRequest());
        })
        .collectList();
}
```

**Execution Order:**
1. Step 1 (Planning) → Complete → then
2. Step 2 (Generation) → Complete → then
3. Step 3 (Validation) → Complete

**Why Sequential?**
- Steps have dependencies (can't validate before generating)
- LLM processing requires context from previous steps
- Ensures data consistency
- Easier error handling and debugging

---

### Potential for **PARALLEL** Execution

The architecture **SUPPORTS** parallel execution for independent tasks:

```java
// Modified version for PARALLEL execution (not currently implemented)
private Mono<List<AgentResponse>> delegateToWorkersParallel(ExecutionPlan plan) {
    return Flux.fromIterable(plan.getSteps())
        .parallel()  // ← Enable parallel processing
        .runOn(Schedulers.parallel())
        .flatMap(step -> {
            Agent agent = findCapableAgent(step.getRequiredCapability());
            return agent.execute(step.toAgentRequest());
        })
        .sequential()
        .collectList();
}
```

**Use Cases for Parallel Execution:**
- ✅ Multiple independent playbook generations
- ✅ Batch server health checks
- ✅ Multiple validations on different playbooks
- ✅ Concurrent monitoring of different executions

**Current Use Cases (Sequential):**
- ✅ Playbook generation workflow (plan → generate → validate)
- ✅ Complex multi-step tasks with dependencies
- ✅ Tasks requiring context from previous steps

---

## Technical Components

### 1. AI Models (Ollama Integration)

| Model | Use Case | Temperature | Agent Assignment |
|-------|----------|-------------|------------------|
| **Llama 3.1** | General reasoning, orchestration | 0.7 | SupervisorAgent, PlanningAgent, ExecutionAgent, ValidationAgent, MonitoringAgent |
| **Mistral** | Code generation, playbooks | 0.5 | PlaybookGenerationAgent |
| **DeepSeek-R1** | Complex reasoning, multi-step planning | 0.6 | PlanningAgent (alternative) |

### 2. Agent Communication

**AgentCommunicator** enables Agent-to-Agent (A2A) messaging:

```java
// Agent can send messages to other agents
protected Mono<Void> sendMessage(Agent targetAgent, AgentMessage message) {
    return communicator.send(targetAgent.getName(), message);
}

// Agent can request response from another agent
protected Mono<AgentResponse> requestFromAgent(Agent targetAgent, AgentRequest request) {
    return communicator.requestResponse(targetAgent.getName(), request);
}
```

### 3. Context Management (MCP)

**ModelContextManager** implements Model Context Protocol:

```java
// Update shared context between agents
protected void updateContext(String contextId, String key, Object value) {
    contextManager.updateContext(contextId, key, value);
}

// Retrieve from shared context
protected Object getFromContext(String contextId, String key) {
    return contextManager.getFromContext(contextId, key);
}
```

### 4. Reactive Programming (Project Reactor)

All agents use **Mono** and **Flux** for reactive/async processing:

```java
public interface Agent {
    Mono<AgentResponse> execute(AgentRequest request);  // Returns Mono for async
}
```

**Benefits:**
- Non-blocking I/O
- Backpressure handling
- Composable async operations
- Better resource utilization

---

## Agent Capabilities

### SupervisorAgent
- **Capability**: ORCHESTRATION
- **LLM**: Llama 3.1
- **Responsibilities**:
  - Analyze incoming requests
  - Create execution plans
  - Delegate to worker agents
  - Aggregate results
  - Error handling and recovery

### PlanningAgent
- **Capability**: PLANNING
- **LLM**: DeepSeek-R1 / Llama 3.1
- **Responsibilities**:
  - Create detailed execution plans
  - Multi-step reasoning
  - Resource allocation planning
  - Dependency analysis

### PlaybookGenerationAgent
- **Capability**: PLAYBOOK_GENERATION
- **LLM**: Mistral (optimized for code)
- **Responsibilities**:
  - Parse playbook requirements
  - **RAG**: Retrieve similar playbooks from database
  - **RAG**: Generate using LLM with context
  - Refine and optimize generated code
  - Support Ansible, Terraform, PowerShell

**RAG Implementation:**
```java
private Mono<GenerationContext> retrieveRelevantExamples(PlaybookRequirements req) {
    // 1. RETRIEVE: Search database for similar playbooks
    List<Playbook> examples = playbookRepository.findByPlaybookType(req.getType());

    // 2. AUGMENT: Add examples to generation context
    return Mono.just(GenerationContext.builder()
        .requirements(req)
        .examples(examples)  // ← Retrieved examples
        .bestPractices(getBestPractices())
        .build());
}

private Mono<GeneratedPlaybook> generatePlaybook(GenerationContext context) {
    // 3. GENERATE: Use LLM with augmented context
    String prompt = buildPromptWithExamples(context);
    return thinkWithContext(systemPrompt, prompt)
        .map(content -> new GeneratedPlaybook(content));
}
```

### ValidationAgent
- **Capability**: VALIDATION
- **LLM**: Llama 3.1
- **Responsibilities**:
  - Validate playbook syntax
  - Check security issues
  - Verify best practices compliance
  - Test configuration correctness

### ExecutionAgent
- **Capability**: EXECUTION
- **LLM**: Llama 3.1
- **Responsibilities**:
  - Execute playbooks on servers
  - Monitor execution progress
  - Handle execution failures
  - Provide real-time feedback

### MonitoringAgent
- **Capability**: MONITORING
- **LLM**: Llama 3.1
- **Responsibilities**:
  - Track system health
  - Monitor execution progress
  - Alert on failures
  - Collect metrics

---

## Communication Patterns

### 1. User → System
```
Frontend → AgentController → AgentOrchestrationService → SupervisorAgent
```

### 2. Supervisor → Worker
```
SupervisorAgent.delegateToWorkers()
    ├→ PlanningAgent.execute()
    ├→ PlaybookGenerationAgent.execute()
    └→ ValidationAgent.execute()
```

### 3. Worker → Worker (A2A)
```
PlaybookGenerationAgent
    └→ sendMessage() → ValidationAgent
         └→ Returns validation result
```

### 4. Agent → Database (RAG)
```
PlaybookGenerationAgent
    └→ PlaybookRepository.findByPlaybookType()
         └→ Retrieve similar examples for context
```

---

## Execution Mode Summary

### Is the Agent System Sequential or Parallel?

**Answer: Hybrid - Currently Sequential, with Parallel Capability**

#### Current Behavior: SEQUENTIAL
✅ Steps execute one after another
✅ Each step waits for previous to complete
✅ Ensures data consistency and dependencies
✅ Easier debugging and error tracking

#### Architecture Supports: PARALLEL
✅ Built on Project Reactor (Flux/Mono)
✅ Can process independent tasks concurrently
✅ Agents are stateless and thread-safe
✅ AgentCommunicator enables concurrent messaging

#### When to Use Each:

**Sequential (Current):**
- Playbook generation workflow (plan → generate → validate)
- Tasks with dependencies
- Context-dependent operations

**Parallel (Future Enhancement):**
- Batch operations (multiple playbooks at once)
- Independent health checks
- Concurrent monitoring
- Multiple user requests

---

## Key Architectural Patterns

1. **Hierarchical Agent Teams**
   - Supervisor delegates to specialized workers
   - Clear separation of concerns
   - Scalable and maintainable

2. **ReAct Pattern (Reasoning + Acting)**
   - Agents "think" before acting
   - LLM provides reasoning
   - Actions based on reasoning

3. **RAG (Retrieval-Augmented Generation)**
   - Retrieve relevant examples from database
   - Augment LLM context with retrieved data
   - Generate better, context-aware output

4. **Reactive Programming**
   - Non-blocking async operations
   - Composable data streams
   - Better resource utilization

5. **Model Context Protocol (MCP)**
   - Shared context between agents
   - State management
   - Context propagation

---

## Performance Characteristics

### Latency Breakdown (Typical Playbook Generation)

1. **Request Analysis**: ~2-3 seconds (LLM call)
2. **Plan Creation**: ~2-3 seconds (LLM call)
3. **Playbook Generation**: ~30-60 seconds (RAG + LLM)
4. **Validation**: ~3-5 seconds (LLM call)
5. **Result Aggregation**: <1 second

**Total**: ~40-75 seconds for complete workflow

### Optimization Opportunities

1. **Cache frequent requests** - Reduce LLM calls
2. **Parallel independent steps** - Reduce total time
3. **Streaming responses** - Progressive UI updates
4. **Pre-warm LLM models** - Reduce cold start
5. **Vector embeddings** - Faster RAG retrieval

---

## Conclusion

The AIMP Multi-Agent System is a sophisticated, production-ready architecture that combines:

- ✅ **Hierarchical organization** for scalability
- ✅ **Sequential execution** for reliability (current)
- ✅ **Parallel capability** for performance (future)
- ✅ **Multiple LLM models** for specialized tasks
- ✅ **RAG pattern** for context-aware generation
- ✅ **Reactive programming** for efficiency
- ✅ **Agent communication** for collaboration

The system is designed to be **flexible, scalable, and maintainable**, with clear patterns and well-defined responsibilities for each agent.
