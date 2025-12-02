# Complete 5-Minute Timeout Configuration

## Overview
All timeout configurations have been updated to support LLM operations taking up to 5 minutes.

## Complete Timeout Chain

### 1. Ollama LLM Client Timeout ⏱️ **5 MINUTES** (NEW!)

**File**: `backend/src/main/java/com/aimp/config/OllamaConfig.java`

```java
@Value("${spring.ai.ollama.timeout.read:300s}")
private Duration readTimeout;  // 300 seconds = 5 minutes

@Value("${spring.ai.ollama.timeout.connect:10s}")
private Duration connectTimeout;  // 10 seconds

@Bean
public OllamaApi ollamaApi(RestTemplateBuilder restTemplateBuilder) {
    return new OllamaApi(ollamaBaseUrl, restClientBuilder,
        restTemplateBuilder
            .setConnectTimeout(connectTimeout)      // 10s to connect
            .setReadTimeout(readTimeout));          // 5min to get response
}
```

**Configuration**: `backend/src/main/resources/application.yml`

```yaml
spring:
  ai:
    ollama:
      base-url: http://localhost:11434
      timeout:
        connect: 10s      # Connection timeout
        read: 300s        # 5 minutes for LLM to generate response
```

### 2. Backend Tomcat Server Timeout ⏱️ **10 MINUTES**

**File**: `backend/src/main/resources/application.yml`

```yaml
server:
  port: 8080
  tomcat:
    connection-timeout: 600000        # 10 minutes (600 seconds)
    keep-alive-timeout: 600000        # 10 minutes keep-alive
    threads:
      max: 200
      min-spare: 10
```

### 3. Frontend HTTP Timeout ⏱️ **5 MINUTES for AI, 10 MINUTES for Execution**

**File**: `frontend/src/app/core/interceptors/timeout.interceptor.ts`

```typescript
private readonly DEFAULT_TIMEOUT = 30000;          // 30 seconds
private readonly AI_GENERATION_TIMEOUT = 300000;   // 5 minutes (300 seconds)
private readonly EXECUTION_TIMEOUT = 600000;       // 10 minutes (600 seconds)

private getTimeoutForRequest(request: HttpRequest<any>): number {
  const url = request.url;

  // AI generation endpoints
  if (url.includes('/playbooks/generate') ||
      url.includes('/agent/chat') ||
      url.includes('/agent/process')) {
    return this.AI_GENERATION_TIMEOUT;  // 5 minutes
  }

  // Execution endpoints
  if (url.includes('/executions/execute')) {
    return this.EXECUTION_TIMEOUT;  // 10 minutes
  }

  return this.DEFAULT_TIMEOUT;  // 30 seconds
}
```

**Registered in**: `frontend/src/app/app.config.ts`

```typescript
providers: [
  // ... other providers
  {
    provide: HTTP_INTERCEPTORS,
    useClass: TimeoutInterceptor,
    multi: true
  }
]
```

## Request Flow with Timeouts

```
User clicks "Generate with AI"
    ↓
Frontend sends HTTP request
    ↓ (5-minute timeout starts)
    ↓
Backend receives request
    ↓ (Tomcat 10-minute connection timeout active)
    ↓
Controller calls AgentOrchestrationService
    ↓
Supervisor Agent delegates to PlaybookGenerationAgent
    ↓
PlaybookGenerationAgent calls Ollama
    ↓ (Ollama client 5-minute read timeout active)
    ↓
Ollama LLM processes request (30-60 seconds typical, up to 5 minutes allowed)
    ↓
Response flows back through the chain
    ↓
Frontend receives playbook
    ✓ Success!
```

## Timeout Hierarchy

1. **Ollama Read Timeout**: 5 minutes (300s)
   - The LLM has up to 5 minutes to generate a response

2. **Frontend HTTP Timeout**: 5 minutes (300s)
   - Frontend waits up to 5 minutes for backend response

3. **Backend Tomcat Timeout**: 10 minutes (600s)
   - Tomcat allows connections to stay open for 10 minutes
   - Provides buffer beyond frontend timeout

## Files Modified

### Backend (2 files)
1. `backend/src/main/java/com/aimp/config/OllamaConfig.java`
   - Added Duration fields for connect and read timeouts
   - Configured OllamaApi with RestTemplateBuilder
   - Set read timeout to 5 minutes (300s)
   - Set connect timeout to 10 seconds

2. `backend/src/main/resources/application.yml`
   - Added Ollama timeout configuration section
   - Increased Tomcat connection-timeout to 10 minutes
   - Added keep-alive-timeout of 10 minutes

### Frontend (2 files)
1. `frontend/src/app/core/interceptors/timeout.interceptor.ts`
   - Increased AI_GENERATION_TIMEOUT from 120s to 300s (5 minutes)
   - Increased EXECUTION_TIMEOUT from 180s to 600s (10 minutes)

2. `frontend/src/app/app.config.ts`
   - Registered TimeoutInterceptor (already done in previous fix)

## Testing After Backend Restart

After starting the backend with these new configurations, test:

1. **Navigate to**: http://localhost:4200/playbooks/generate
2. **Enter description**: "Install and configure Apache web server with SSL"
3. **Select type**: Ansible
4. **Click**: "Generate Playbook"
5. **Wait**: System shows "This may take 30-60 seconds" (but allows up to 5 minutes)
6. **Expected**: Playbook generates successfully without timeout

## Typical LLM Generation Times

Based on AGENT_ARCHITECTURE_GUIDE.md and real-world usage:

- **Simple playbook**: 30-60 seconds
- **Complex playbook**: 60-120 seconds
- **Very complex with RAG**: 120-240 seconds (2-4 minutes)
- **Maximum allowed**: 300 seconds (5 minutes)

## Error Handling

If timeout still occurs after 5 minutes:

1. Frontend shows clear error message (no logout)
2. User can:
   - Simplify the request
   - Try again
   - Check if Ollama is running and responsive
3. Backend logs will show timeout details

## Monitoring Timeouts

Check backend logs for:
```
ERROR c.a.agent.PlaybookGenerationAgent - Timeout calling Ollama
```

Check frontend console for:
```
Network error or timeout: TimeoutError
```

## Next Steps After Backend Starts

1. Start backend manually (with new configuration)
2. Frontend is already running with updated timeouts
3. Test AI playbook generation
4. Monitor actual generation times
5. Adjust timeouts if needed based on real usage

## Additional Notes

- **JWT token expiration**: Still 24 hours (unchanged, not related to timeouts)
- **Session policy**: STATELESS (JWT-based, no server sessions)
- **WebSocket timeout**: Not configured yet (future enhancement)
- **Database operations**: Not affected by these timeouts
