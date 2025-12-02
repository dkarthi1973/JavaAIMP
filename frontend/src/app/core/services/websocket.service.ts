import { Injectable } from '@angular/core';
import { Observable, Subject } from 'rxjs';
import SockJS from 'sockjs-client';
import { CompatClient, IMessage, Stomp } from '@stomp/stompjs';
import { environment } from '../../../environments/environment';

export interface WebSocketMessage {
  type: string;
  data: any;
  timestamp: string;
}

@Injectable({
  providedIn: 'root'
})
export class WebSocketService {
  private stompClient: CompatClient | null = null;
  private connected = false;
  private apiUrl = environment.apiUrl || 'http://localhost:8080';

  private executionUpdates$ = new Subject<WebSocketMessage>();
  private logEntries$ = new Subject<WebSocketMessage>();
  private notifications$ = new Subject<WebSocketMessage>();

  constructor() {}

  connect(): Promise<void> {
    return new Promise((resolve, reject) => {
      if (this.connected) {
        resolve();
        return;
      }

      const socket = new SockJS(`${this.apiUrl}/ws`);
      this.stompClient = Stomp.over(socket);

      // Disable debug logging in production
      if (environment.production) {
        this.stompClient.debug = () => {};
      }

      this.stompClient.connect(
        {},
        (frame: any) => {
          console.log('WebSocket connected:', frame);
          this.connected = true;
          resolve();
        },
        (error: any) => {
          console.error('WebSocket connection error:', error);
          this.connected = false;
          reject(error);
        }
      );
    });
  }

  disconnect(): void {
    if (this.stompClient && this.connected) {
      this.stompClient.disconnect(() => {
        console.log('WebSocket disconnected');
        this.connected = false;
      });
    }
  }

  isConnected(): boolean {
    return this.connected;
  }

  // Subscribe to execution updates
  subscribeToExecution(executionId: string): Observable<WebSocketMessage> {
    return new Observable(observer => {
      if (!this.stompClient || !this.connected) {
        console.error('WebSocket not connected');
        return;
      }

      const subscription = this.stompClient.subscribe(
        `/topic/executions/${executionId}`,
        (message: IMessage) => {
          const data = JSON.parse(message.body);
          observer.next({
            type: 'EXECUTION_UPDATE',
            data,
            timestamp: new Date().toISOString()
          });
        }
      );

      // Cleanup on unsubscribe
      return () => {
        subscription.unsubscribe();
      };
    });
  }

  // Subscribe to execution logs
  subscribeToExecutionLogs(executionId: string): Observable<WebSocketMessage> {
    return new Observable(observer => {
      if (!this.stompClient || !this.connected) {
        console.error('WebSocket not connected');
        return;
      }

      const subscription = this.stompClient.subscribe(
        `/topic/executions/${executionId}/logs`,
        (message: IMessage) => {
          const data = JSON.parse(message.body);
          observer.next({
            type: 'LOG_ENTRY',
            data,
            timestamp: new Date().toISOString()
          });
        }
      );

      return () => {
        subscription.unsubscribe();
      };
    });
  }

  // Subscribe to global notifications
  subscribeToNotifications(): Observable<WebSocketMessage> {
    return new Observable(observer => {
      if (!this.stompClient || !this.connected) {
        console.error('WebSocket not connected');
        return;
      }

      const subscription = this.stompClient.subscribe(
        '/topic/notifications',
        (message: IMessage) => {
          const data = JSON.parse(message.body);
          observer.next({
            type: 'NOTIFICATION',
            data,
            timestamp: new Date().toISOString()
          });
        }
      );

      return () => {
        subscription.unsubscribe();
      };
    });
  }

  // Send message to server
  send(destination: string, body: any): void {
    if (!this.stompClient || !this.connected) {
      console.error('WebSocket not connected');
      return;
    }

    this.stompClient.send(destination, {}, JSON.stringify(body));
  }

  // Get observables for components to subscribe
  getExecutionUpdates(): Observable<WebSocketMessage> {
    return this.executionUpdates$.asObservable();
  }

  getLogEntries(): Observable<WebSocketMessage> {
    return this.logEntries$.asObservable();
  }

  getNotifications(): Observable<WebSocketMessage> {
    return this.notifications$.asObservable();
  }
}
