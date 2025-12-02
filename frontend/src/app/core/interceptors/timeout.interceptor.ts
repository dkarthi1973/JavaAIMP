import { Injectable } from '@angular/core';
import { HttpEvent, HttpHandler, HttpInterceptor, HttpRequest } from '@angular/common/http';
import { Observable, timeout } from 'rxjs';

/**
 * HTTP Timeout Interceptor
 *
 * Adds appropriate timeout values for different types of requests:
 * - AI generation requests: 120 seconds (playbook generation takes 30-60 seconds)
 * - Regular API requests: 30 seconds
 */
@Injectable()
export class TimeoutInterceptor implements HttpInterceptor {

  private readonly DEFAULT_TIMEOUT = 30000; // 30 seconds
  private readonly AI_GENERATION_TIMEOUT = 600000; // 600 seconds (10 minutes)
  private readonly EXECUTION_TIMEOUT = 900000; // 900 seconds (15 minutes) for playbook execution

  intercept(request: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    const timeoutValue = this.getTimeoutForRequest(request);

    return next.handle(request).pipe(
      timeout(timeoutValue)
    );
  }

  private getTimeoutForRequest(request: HttpRequest<any>): number {
    const url = request.url;

    // AI generation endpoints need longer timeout
    if (url.includes('/playbooks/generate') ||
        url.includes('/agent/chat') ||
        url.includes('/agent/process')) {
      return this.AI_GENERATION_TIMEOUT;
    }

    // Execution endpoints need even longer timeout
    if (url.includes('/executions/execute')) {
      return this.EXECUTION_TIMEOUT;
    }

    // Default timeout for regular API calls
    return this.DEFAULT_TIMEOUT;
  }
}
