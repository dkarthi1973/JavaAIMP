# Timeout Configuration - Increased to 10 Minutes

## Issue Identified

Based on backend logs, the AI playbook generation is taking **more than 5 minutes**:

```
2025-12-02 10:10:05 - [PlaybookGenerationAgent] Generating ANSIBLE playbook
2025-12-02 10:14:21 - [PlaybookGenerationAgent] Refining generated playbook
```

- Generation started: 10:10:05
- Still refining: 10:14:21
- **Elapsed time: 4 minutes 16 seconds (and still processing)**

The previous 5-minute frontend timeout was causing the request to fail before the backend completed generation.

## Solution: Increased All Timeouts to 10 Minutes

### 1. Frontend HTTP Timeout - 10 MINUTES ✅

**File**: `frontend/src/app/core/interceptors/timeout.interceptor.ts`

```typescript
private readonly DEFAULT_TIMEOUT = 30000;          // 30 seconds
private readonly AI_GENERATION_TIMEOUT = 600000;   // 10 minutes (600 seconds)
private readonly EXECUTION_TIMEOUT = 900000;       // 15 minutes (900 seconds)
```

**Changed from**: 5 minutes → **10 minutes**

### 2. Backend Ollama Timeout - 10 MINUTES ✅

**File**: `backend/src/main/resources/application.yml`

```yaml
spring:
  ai:
    ollama:
      timeout:
        connect: 10    # 10 seconds to connect
        read: 600      # 10 minutes (600 seconds) for LLM response
```

**Changed from**: 5 minutes → **10 minutes**

### 3. Backend Tomcat Timeout - 10 MINUTES ✅

**File**: `backend/src/main/resources/application.yml`

```yaml
server:
  tomcat:
    connection-timeout: 600000        # 10 minutes (600 seconds)
    keep-alive-timeout: 600000        # 10 minutes
```

**Already configured**: 10 minutes (no change needed)

### 4. User Interface Message Updated ✅

**File**: `frontend/src/app/features/playbooks/playbook-generate.component.ts`

```html
<p>AI is generating your playbook...</p>
<p class="sub-text">This may take 1-5 minutes depending on complexity</p>
```

**Changed from**: "30-60 seconds" → **"1-5 minutes depending on complexity"**

## Complete Timeout Chain (Updated)

```
User clicks "Generate with AI"
    ↓
Frontend sends HTTP request
    ↓ (10-minute timeout)
    ↓
Backend receives request
    ↓ (Tomcat 10-minute connection timeout)
    ↓
AgentOrchestrationService → SupervisorAgent → PlaybookGenerationAgent
    ↓
Calls Ollama LLM
    ↓ (Ollama client 10-minute read timeout)
    ↓
LLM generates playbook (may take 1-8 minutes for complex requests)
    ↓ (10-minute timeout allows completion)
    ↓
Response flows back
    ↓
Frontend receives playbook
    ✓ Success!
```

## Actual Generation Times Observed

From your backend logs:

- **Initial generation**: ~4 minutes
- **Refinement step**: Additional time (in progress when timeout occurred)
- **Total estimated**: 5-8 minutes for complex playbooks

## Files Modified

### Backend (2 files)
1. ✅ `backend/src/main/java/com/aimp/config/OllamaConfig.java` - Uses WebClient with 10-min timeout
2. ✅ `backend/src/main/resources/application.yml` - Ollama read timeout: 600 seconds

### Frontend (2 files)
1. ✅ `frontend/src/app/core/interceptors/timeout.interceptor.ts` - AI timeout: 600 seconds
2. ✅ `frontend/src/app/features/playbooks/playbook-generate.component.ts` - Updated message

## Next Steps

### 1. Restart Backend

```bash
cd D:\karthi\workspace\mtest\javaintelligentplatform\backend
mvn spring-boot:run
```

Wait for:
```
Started AimpApplication in X.XXX seconds
```

### 2. Restart Frontend

The frontend dev server should automatically reload with the new build. If not:

```bash
cd D:\karthi\workspace\mtest\javaintelligentplatform\frontend
npm start
```

### 3. Test AI Generation

1. Navigate to: http://localhost:4200/playbooks/generate
2. Enter description: "Install and configure Apache web server on Ubuntu with SSL enabled"
3. Select type: Ansible
4. Click "Generate Playbook"
5. **Wait**: The spinner will show "This may take 1-5 minutes depending on complexity"
6. **Expected**: Playbook generates successfully within 10 minutes

## Why This Works Now

### Before (5-minute timeout):
```
Frontend timeout: 5 minutes
Backend working: 5+ minutes (generation + refinement)
Result: ❌ Frontend times out, shows error, backend keeps working
```

### After (10-minute timeout):
```
Frontend timeout: 10 minutes
Backend working: 5-8 minutes (generation + refinement)
Result: ✓ Frontend waits, backend completes, playbook returned successfully
```

## Monitoring

Watch backend logs for timing:
```
2025-12-02 HH:MM:SS - [PlaybookGenerationAgent] Generating ANSIBLE playbook
2025-12-02 HH:MM:SS - [PlaybookGenerationAgent] Refining generated playbook
2025-12-02 HH:MM:SS - [PlaybookGenerationAgent] Generation complete
```

Calculate actual time to understand your LLM performance.

## Performance Optimization (Future)

If 10 minutes is still too long for user experience, consider:

1. **Use faster LLM model**: Try smaller models for simpler playbooks
2. **Implement streaming**: Show progress as LLM generates
3. **Server-Sent Events (SSE)**: Push updates to frontend in real-time
4. **Background processing**: Queue the request, send email when done
5. **Caching**: Cache common playbook patterns
6. **RAG optimization**: Reduce retrieval examples if database is large

## Timeout Summary

| Layer | Previous | Current | Purpose |
|-------|----------|---------|---------|
| Frontend HTTP | 5 min | **10 min** | Wait for backend response |
| Backend Ollama | 5 min | **10 min** | Wait for LLM generation |
| Backend Tomcat | 10 min | **10 min** | Keep connection alive |
| Execution | 10 min | **15 min** | Playbook execution |

All timeouts are now aligned to support complex AI generation taking up to 10 minutes.
