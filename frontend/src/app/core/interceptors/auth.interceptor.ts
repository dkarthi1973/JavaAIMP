import { Injectable } from '@angular/core';
import {
  HttpRequest,
  HttpHandler,
  HttpEvent,
  HttpInterceptor,
  HttpErrorResponse
} from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { AuthService } from '../services/auth.service';
import { Router } from '@angular/router';

@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  intercept(request: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    // Get the auth token from the service
    const token = this.authService.getToken();

    // Clone the request and add the authorization header
    if (token) {
      request = request.clone({
        setHeaders: {
          Authorization: `Bearer ${token}`
        }
      });
    }

    // Add Content-Type header if not already present
    if (!request.headers.has('Content-Type')) {
      request = request.clone({
        setHeaders: {
          'Content-Type': 'application/json'
        }
      });
    }

    return next.handle(request).pipe(
      catchError((error: any) => {
        // Only logout on 401 Unauthorized errors from the server
        // Don't logout on timeout errors or network errors
        if (error.status === 401) {
          console.warn('Authentication failed (401), redirecting to login');
          this.authService.logout();
          this.router.navigate(['/login'], {
            queryParams: { returnUrl: this.router.url, reason: 'session_expired' }
          });
        } else if (error.status === 403) {
          // Forbidden - show error message or redirect
          console.error('Access forbidden (403):', error);
        } else if (error.status === 0 || error.name === 'TimeoutError') {
          // Network error or timeout - don't logout, just log it
          console.error('Network error or timeout:', error);
        }
        return throwError(() => error);
      })
    );
  }
}
