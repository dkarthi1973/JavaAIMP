import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface ApiResponse<T> {
  success: boolean;
  data: T;
  message?: string;
  timestamp: string;
}

@Injectable({
  providedIn: 'root'
})
export class ApiService {
  private apiUrl = environment.apiUrl || 'http://localhost:8080';

  constructor(private http: HttpClient) {}

  // Generic HTTP methods
  get<T>(endpoint: string, params?: HttpParams): Observable<ApiResponse<T>> {
    return this.http.get<ApiResponse<T>>(`${this.apiUrl}${endpoint}`, { params });
  }

  post<T>(endpoint: string, body: any): Observable<ApiResponse<T>> {
    return this.http.post<ApiResponse<T>>(`${this.apiUrl}${endpoint}`, body);
  }

  put<T>(endpoint: string, body: any): Observable<ApiResponse<T>> {
    return this.http.put<ApiResponse<T>>(`${this.apiUrl}${endpoint}`, body);
  }

  delete<T>(endpoint: string): Observable<ApiResponse<T>> {
    return this.http.delete<ApiResponse<T>>(`${this.apiUrl}${endpoint}`);
  }

  // Playbook endpoints
  getPlaybooks(page: number = 0, size: number = 20): Observable<ApiResponse<any>> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    return this.get('/api/playbooks', params);
  }

  getPlaybook(id: number): Observable<ApiResponse<any>> {
    return this.get(`/api/playbooks/${id}`);
  }

  createPlaybook(playbook: any): Observable<ApiResponse<any>> {
    return this.post('/api/playbooks', playbook);
  }

  generatePlaybook(request: any): Observable<ApiResponse<any>> {
    return this.post('/api/playbooks/generate', request);
  }

  validatePlaybook(id: number): Observable<ApiResponse<any>> {
    return this.post(`/api/playbooks/${id}/validate`, {});
  }

  publishPlaybook(id: number): Observable<ApiResponse<any>> {
    return this.post(`/api/playbooks/${id}/publish`, {});
  }

  clonePlaybook(id: number): Observable<ApiResponse<any>> {
    return this.post(`/api/playbooks/${id}/clone`, {});
  }

  deletePlaybook(id: number): Observable<ApiResponse<any>> {
    return this.delete(`/api/playbooks/${id}`);
  }

  getPlaybookStatistics(): Observable<ApiResponse<any>> {
    return this.get('/api/playbooks/statistics');
  }

  // Execution endpoints
  getExecutions(page: number = 0, size: number = 20): Observable<ApiResponse<any>> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    return this.get('/api/executions', params);
  }

  getExecution(jobId: string): Observable<ApiResponse<any>> {
    return this.get(`/api/executions/${jobId}`);
  }

  getExecutionDetails(jobId: string): Observable<ApiResponse<any>> {
    return this.get(`/api/executions/${jobId}`);
  }

  executePlaybook(request: any): Observable<ApiResponse<any>> {
    return this.post('/api/executions/execute', request);
  }

  cancelExecution(jobId: string): Observable<ApiResponse<any>> {
    return this.post(`/api/executions/${jobId}/cancel`, {});
  }

  retryExecution(jobId: string): Observable<ApiResponse<any>> {
    return this.post(`/api/executions/${jobId}/retry`, {});
  }

  approveExecution(jobId: string): Observable<ApiResponse<any>> {
    return this.post(`/api/executions/${jobId}/approve`, {});
  }

  rejectExecution(jobId: string, reason: string): Observable<ApiResponse<any>> {
    return this.post(`/api/executions/${jobId}/reject`, { reason });
  }

  getExecutionLogs(jobId: string): Observable<ApiResponse<any>> {
    return this.get(`/api/executions/${jobId}/logs`);
  }

  getExecutionStatistics(): Observable<ApiResponse<any>> {
    return this.get('/api/executions/statistics');
  }

  // Server endpoints
  getServers(page: number = 0, size: number = 20): Observable<ApiResponse<any>> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    return this.get('/api/servers', params);
  }

  getServer(id: number): Observable<ApiResponse<any>> {
    return this.get(`/api/servers/${id}`);
  }

  createServer(server: any): Observable<ApiResponse<any>> {
    return this.post('/api/servers', server);
  }

  updateServer(id: number, server: any): Observable<ApiResponse<any>> {
    return this.put(`/api/servers/${id}`, server);
  }

  deleteServer(id: number): Observable<ApiResponse<any>> {
    return this.delete(`/api/servers/${id}`);
  }

  checkServerHealth(id: number): Observable<ApiResponse<any>> {
    return this.post(`/api/servers/${id}/health`, {});
  }

  testServerConnection(connectionData: any): Observable<ApiResponse<any>> {
    return this.post('/api/servers/test-connection', connectionData);
  }

  // Workflow endpoints
  getWorkflows(): Observable<ApiResponse<any>> {
    return this.get('/api/workflows');
  }

  getWorkflow(id: number): Observable<ApiResponse<any>> {
    return this.get(`/api/workflows/${id}`);
  }

  createWorkflow(workflow: any): Observable<ApiResponse<any>> {
    return this.post('/api/workflows', workflow);
  }

  updateWorkflow(id: number, workflow: any): Observable<ApiResponse<any>> {
    return this.put(`/api/workflows/${id}`, workflow);
  }

  deleteWorkflow(id: number): Observable<ApiResponse<any>> {
    return this.delete(`/api/workflows/${id}`);
  }

  // Agent endpoints
  chat(message: string, conversationId?: string): Observable<ApiResponse<any>> {
    return this.post('/api/agent/chat', {
      message,
      conversationId: conversationId || null
    });
  }

  processAgentRequest(request: any): Observable<ApiResponse<any>> {
    return this.post('/api/agent/process', request);
  }

  getAgentHealth(): Observable<ApiResponse<any>> {
    return this.get('/api/agent/health');
  }
}
