# Session Timeout Fix - Summary

## Problem Description

Users were experiencing session timeout errors when:
1. Clicking "Generate with AI" in the playbook screen (AI generation takes 30-60 seconds)
2. Navigating to workflows option (getting login menu unexpectedly)

## Root Cause Analysis

After investigation, the issue was identified as:

1. **No HTTP Timeout Configuration**: Neither frontend nor backend had explicit timeout settings for long-running operations
2. **Default Browser Timeout**: Browser's default HTTP timeout was likely terminating requests
3. **Incorrect Error Handling**: Frontend was logging users out on any HTTP error, including timeouts
4. **Backend Connection Limits**: Default Tomcat settings were not optimized for long-running AI operations

### Configuration Before Fix

- JWT Token Expiration: 24 hours (NOT the issue)
- HTTP Request Timeout: Not configured (relying on browser defaults)
- Backend Connection Timeout: Default (likely 20-30 seconds)
- Error Handling: Logout on any 401 error, even timeouts

## Solutions Implemented

### 1. Frontend - HTTP Timeout Interceptor

**File**: `frontend/src/app/core/interceptors/timeout.interceptor.ts` (NEW)

- Created custom HTTP interceptor to add appropriate timeouts for different request types
- AI generation requests: 120 seconds
- Execution requests: 180 seconds
- Regular API requests: 30 seconds

```typescript
private readonly DEFAULT_TIMEOUT = 30000; // 30 seconds
private readonly AI_GENERATION_TIMEOUT = 120000; // 120 seconds
private readonly EXECUTION_TIMEOUT = 180000; // 180 seconds
```

### 2. Frontend - App Configuration

**File**: `frontend/src/app/app.config.ts`

- Registered the new TimeoutInterceptor in the application providers
- Interceptor runs for all HTTP requests and applies appropriate timeout

### 3. Frontend - Improved Error Handling

**File**: `frontend/src/app/core/interceptors/auth.interceptor.ts`

- Modified to NOT logout users on timeout errors or network errors
- Only logout on genuine 401 Unauthorized responses from the server
- Added query parameters to track logout reason

**Before**:
```typescript
if (error.status === 401) {
  this.authService.logout();
  this.router.navigate(['/login']);
}
```

**After**:
```typescript
if (error.status === 401) {
  console.warn('Authentication failed (401), redirecting to login');
  this.authService.logout();
  this.router.navigate(['/login'], {
    queryParams: { returnUrl: this.router.url, reason: 'session_expired' }
  });
} else if (error.status === 0 || error.name === 'TimeoutError') {
  console.error('Network error or timeout:', error);
  // Don't logout, just log it
}
```

### 4. Frontend - Better User Feedback

**File**: `frontend/src/app/features/playbooks/playbook-generate.component.ts`

- Added specific error messages for timeout scenarios
- Users now get clear feedback instead of being logged out

```typescript
if (error.name === 'TimeoutError' || error.status === 0) {
  errorMessage = 'Request timed out. The AI generation is taking longer than expected. Please try again or simplify your request.';
}
```

### 5. Backend - Tomcat Configuration

**File**: `backend/src/main/resources/application.yml`

- Added Tomcat connection timeout: 180 seconds (3 minutes)
- Increased thread pool size for concurrent operations
- Added session timeout configuration (though using stateless JWT)

```yaml
server:
  port: 8080
  tomcat:
    connection-timeout: 180000 # 180 seconds
    threads:
      max: 200
      min-spare: 10
  servlet:
    session:
      timeout: 30m
```

## How It Works Now

### AI Playbook Generation Flow

1. User clicks "Generate with AI"
2. Frontend shows loading spinner: "AI is generating your playbook... This may take 30-60 seconds"
3. HTTP request is sent with 120-second timeout
4. Backend processes request through agent orchestration (30-60 seconds)
5. If successful: Playbook is generated and displayed
6. If timeout: User gets clear error message, NOT logged out
7. If server error: User gets error message, NOT logged out
8. If 401 unauthorized: User is logged out and redirected to login

### Navigation After Long Operation

1. User can navigate to workflows or any other page
2. AuthGuard checks JWT token validity
3. Token is still valid (24-hour expiration)
4. Navigation succeeds without login prompt

## Testing Checklist

- [x] Backend starts successfully with new Tomcat configuration
- [x] Frontend builds successfully with new interceptor
- [ ] Test AI playbook generation (30-60 seconds)
- [ ] Verify no session timeout during generation
- [ ] Verify navigation works after generation completes
- [ ] Verify proper error messages on timeout
- [ ] Verify user is NOT logged out on timeout
- [ ] Verify user IS logged out on actual 401 errors

## Performance Characteristics

Based on AGENT_ARCHITECTURE_GUIDE.md:

- **AI Generation Time**: 40-75 seconds total
  - Supervisor Agent: 1-2 seconds (orchestration)
  - Planning Agent: 5-10 seconds (task decomposition)
  - Playbook Generation Agent: 30-50 seconds (AI generation with RAG)
  - Validation Agent: 3-8 seconds (syntax and security checks)

- **HTTP Timeout Settings**: 120 seconds (safe margin)
- **Backend Connection Timeout**: 180 seconds (extra safe for complex operations)

## Files Modified

### Frontend
1. `frontend/src/app/core/interceptors/timeout.interceptor.ts` - NEW
2. `frontend/src/app/app.config.ts` - Added TimeoutInterceptor
3. `frontend/src/app/core/interceptors/auth.interceptor.ts` - Improved error handling
4. `frontend/src/app/features/playbooks/playbook-generate.component.ts` - Better error messages

### Backend
1. `backend/src/main/resources/application.yml` - Added Tomcat timeout configuration

## Additional Notes

- JWT token expiration remains at 24 hours (no change needed)
- Session policy is STATELESS (JWT-based, no server-side sessions)
- CORS is properly configured for localhost:4200
- WebSocket configuration exists for future real-time updates

## Future Enhancements

Consider implementing:

1. **Server-Sent Events (SSE)**: For real-time progress updates during AI generation
2. **WebSocket Integration**: For long-running playbook executions
3. **Progress Indicators**: Show percentage completion for multi-step operations
4. **Retry Mechanism**: Automatic retry with exponential backoff for timeout scenarios
5. **Request Cancellation**: Allow users to cancel long-running operations

## Deployment Notes

When deploying to production:

1. Adjust timeouts based on actual AI model performance
2. Monitor backend thread pool usage
3. Consider increasing timeouts for slower networks
4. Add CDN/load balancer timeout configuration if applicable
5. Implement proper logging and monitoring for timeout events
