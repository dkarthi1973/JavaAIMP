import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatChipsModule } from '@angular/material/chips';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTabsModule } from '@angular/material/tabs';
import { MatExpansionModule } from '@angular/material/expansion';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { ApiService } from '../../core/services/api.service';
import { WebSocketService } from '../../core/services/websocket.service';
import { Subscription, interval } from 'rxjs';
import { switchMap } from 'rxjs/operators';

@Component({
  selector: 'app-execution-detail',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatChipsModule,
    MatProgressBarModule,
    MatTabsModule,
    MatExpansionModule,
    MatSnackBarModule
  ],
  template: `
    <div class="execution-detail-container">
      <div class="header">
        <button mat-icon-button (click)="goBack()">
          <mat-icon>arrow_back</mat-icon>
        </button>
        <div class="header-info">
          <h1>Execution Details</h1>
          <span class="job-id">{{ jobId }}</span>
        </div>
        <div class="header-actions">
          <button mat-button *ngIf="execution?.status === 'RUNNING'" (click)="cancelExecution()" color="warn">
            <mat-icon>stop</mat-icon>
            Cancel
          </button>
          <button mat-button *ngIf="execution?.status === 'FAILED'" (click)="retryExecution()">
            <mat-icon>replay</mat-icon>
            Retry
          </button>
          <button mat-icon-button (click)="refresh()">
            <mat-icon>refresh</mat-icon>
          </button>
        </div>
      </div>

      <div class="status-banner" [class]="execution?.status?.toLowerCase()">
        <mat-icon>{{ getStatusIcon() }}</mat-icon>
        <div>
          <strong>{{ execution?.status || 'Loading...' }}</strong>
          <p *ngIf="execution?.status === 'RUNNING'">Execution in progress...</p>
          <p *ngIf="execution?.status === 'COMPLETED'">Execution completed successfully</p>
          <p *ngIf="execution?.status === 'FAILED'">Execution failed - check logs for details</p>
        </div>
        <mat-progress-bar
          *ngIf="execution?.status === 'RUNNING'"
          mode="determinate"
          [value]="execution?.progress || 0"
        ></mat-progress-bar>
      </div>

      <mat-tab-group *ngIf="execution">
        <!-- Overview Tab -->
        <mat-tab label="Overview">
          <mat-card class="info-card">
            <mat-card-header>
              <mat-card-title>Execution Information</mat-card-title>
            </mat-card-header>
            <mat-card-content>
              <div class="info-grid">
                <div class="info-item">
                  <label>Playbook</label>
                  <span>{{ execution.playbook?.name || '-' }}</span>
                </div>
                <div class="info-item">
                  <label>Status</label>
                  <mat-chip [class]="'status-chip ' + execution.status.toLowerCase()">
                    {{ execution.status }}
                  </mat-chip>
                </div>
                <div class="info-item">
                  <label>Approval Status</label>
                  <mat-chip
                    *ngIf="execution.approvalStatus"
                    [class]="'approval-chip ' + execution.approvalStatus.toLowerCase()"
                  >
                    {{ execution.approvalStatus }}
                  </mat-chip>
                  <span *ngIf="!execution.approvalStatus">-</span>
                </div>
                <div class="info-item">
                  <label>Progress</label>
                  <span>{{ execution.progress || 0 }}%</span>
                </div>
                <div class="info-item">
                  <label>Started At</label>
                  <span>{{ execution.startTime | date:'medium' }}</span>
                </div>
                <div class="info-item">
                  <label>Duration</label>
                  <span>{{ formatDuration(execution.duration) }}</span>
                </div>
                <div class="info-item">
                  <label>Initiated By</label>
                  <span>{{ execution.initiatedBy || 'System' }}</span>
                </div>
                <div class="info-item">
                  <label>Target Servers</label>
                  <span>{{ execution.targetServers?.length || 0 }}</span>
                </div>
              </div>
            </mat-card-content>
          </mat-card>

          <mat-card class="servers-card">
            <mat-card-header>
              <mat-card-title>Target Servers</mat-card-title>
            </mat-card-header>
            <mat-card-content>
              <div class="servers-list">
                <div
                  *ngFor="let server of execution.targetServers"
                  class="server-item"
                >
                  <mat-icon>dns</mat-icon>
                  <span>{{ server }}</span>
                </div>
                <p *ngIf="!execution.targetServers || execution.targetServers.length === 0">
                  No target servers specified
                </p>
              </div>
            </mat-card-content>
          </mat-card>
        </mat-tab>

        <!-- Logs Tab -->
        <mat-tab label="Logs">
          <mat-card class="logs-card">
            <mat-card-header>
              <mat-card-title>Execution Logs</mat-card-title>
              <button mat-icon-button (click)="refreshLogs()">
                <mat-icon>refresh</mat-icon>
              </button>
            </mat-card-header>
            <mat-card-content>
              <div class="logs-container" #logsContainer>
                <div *ngIf="logs.length === 0" class="no-logs">
                  <mat-icon>description</mat-icon>
                  <p>No logs available yet</p>
                </div>
                <div *ngFor="let log of logs" class="log-entry" [class]="log.level?.toLowerCase()">
                  <span class="log-time">{{ log.timestamp | date:'HH:mm:ss' }}</span>
                  <span class="log-level">{{ log.level }}</span>
                  <span class="log-message">{{ log.message }}</span>
                </div>
              </div>
            </mat-card-content>
          </mat-card>
        </mat-tab>

        <!-- Results Tab -->
        <mat-tab label="Results">
          <mat-card class="results-card">
            <mat-card-header>
              <mat-card-title>Execution Results</mat-card-title>
            </mat-card-header>
            <mat-card-content>
              <div *ngIf="execution.result" class="result-content">
                <pre>{{ formatResult(execution.result) }}</pre>
              </div>
              <div *ngIf="!execution.result" class="no-results">
                <mat-icon>inbox</mat-icon>
                <p>No results available yet</p>
              </div>
            </mat-card-content>
          </mat-card>
        </mat-tab>
      </mat-tab-group>
    </div>
  `,
  styles: [`
    .execution-detail-container {
      padding: 24px;
      max-width: 1400px;
      margin: 0 auto;
    }

    .header {
      display: flex;
      align-items: center;
      gap: 16px;
      margin-bottom: 24px;
    }

    .header-info {
      flex: 1;
    }

    .header h1 {
      font-size: 28px;
      font-weight: 500;
      margin: 0 0 4px 0;
      color: #333;
    }

    .job-id {
      font-family: monospace;
      font-size: 14px;
      color: #666;
    }

    .header-actions {
      display: flex;
      gap: 8px;
    }

    .status-banner {
      display: flex;
      align-items: center;
      gap: 16px;
      padding: 20px;
      border-radius: 8px;
      margin-bottom: 24px;
      position: relative;
      overflow: hidden;
    }

    .status-banner mat-icon {
      font-size: 48px;
      width: 48px;
      height: 48px;
    }

    .status-banner div {
      flex: 1;
    }

    .status-banner strong {
      font-size: 20px;
      display: block;
      margin-bottom: 4px;
    }

    .status-banner p {
      margin: 0;
      opacity: 0.9;
    }

    .status-banner.running {
      background: linear-gradient(135deg, #2196f3 0%, #1976d2 100%);
      color: white;
    }

    .status-banner.completed {
      background: linear-gradient(135deg, #4caf50 0%, #388e3c 100%);
      color: white;
    }

    .status-banner.failed {
      background: linear-gradient(135deg, #f44336 0%, #d32f2f 100%);
      color: white;
    }

    .status-banner.pending {
      background: linear-gradient(135deg, #ff9800 0%, #f57c00 100%);
      color: white;
    }

    .status-banner mat-progress-bar {
      position: absolute;
      bottom: 0;
      left: 0;
      right: 0;
    }

    .info-card, .servers-card, .logs-card, .results-card {
      margin-top: 24px;
    }

    .info-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
      gap: 24px;
      margin-top: 16px;
    }

    .info-item {
      display: flex;
      flex-direction: column;
      gap: 8px;
    }

    .info-item label {
      font-weight: 600;
      font-size: 13px;
      color: #666;
      text-transform: uppercase;
    }

    .info-item span {
      font-size: 16px;
      color: #333;
    }

    .status-chip {
      font-size: 12px;
      min-height: 24px;
      width: fit-content;
    }

    .status-chip.running { background-color: #2196f3; color: white; }
    .status-chip.completed { background-color: #4caf50; color: white; }
    .status-chip.failed { background-color: #f44336; color: white; }
    .status-chip.pending { background-color: #ff9800; color: white; }

    .approval-chip {
      font-size: 11px;
      min-height: 20px;
      width: fit-content;
    }

    .approval-chip.pending { background-color: #ff9800; color: white; }
    .approval-chip.approved { background-color: #4caf50; color: white; }
    .approval-chip.rejected { background-color: #f44336; color: white; }

    .servers-list {
      display: flex;
      flex-direction: column;
      gap: 12px;
      margin-top: 16px;
    }

    .server-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px;
      background-color: #f5f5f5;
      border-radius: 6px;
    }

    .server-item mat-icon {
      color: #1976d2;
    }

    .logs-container {
      font-family: 'Courier New', monospace;
      font-size: 13px;
      background-color: #1e1e1e;
      color: #d4d4d4;
      padding: 16px;
      border-radius: 4px;
      max-height: 500px;
      overflow-y: auto;
      margin-top: 16px;
    }

    .log-entry {
      padding: 4px 0;
      display: flex;
      gap: 12px;
    }

    .log-time {
      color: #858585;
      min-width: 80px;
    }

    .log-level {
      font-weight: bold;
      min-width: 60px;
    }

    .log-entry.info .log-level { color: #4fc3f7; }
    .log-entry.warn .log-level { color: #ffb74d; }
    .log-entry.error .log-level { color: #e57373; }
    .log-entry.success .log-level { color: #81c784; }

    .log-message {
      flex: 1;
    }

    .no-logs, .no-results {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 48px;
      color: #666;
    }

    .no-logs mat-icon, .no-results mat-icon {
      font-size: 64px;
      width: 64px;
      height: 64px;
      opacity: 0.5;
      margin-bottom: 16px;
    }

    .result-content {
      margin-top: 16px;
      background-color: #1e1e1e;
      padding: 16px;
      border-radius: 4px;
    }

    .result-content pre {
      margin: 0;
      color: #d4d4d4;
      font-family: 'Courier New', monospace;
      font-size: 13px;
      line-height: 1.5;
      white-space: pre-wrap;
      word-wrap: break-word;
    }
  `]
})
export class ExecutionDetailComponent implements OnInit, OnDestroy {
  jobId: string = '';
  execution: any = null;
  logs: any[] = [];
  private refreshSubscription?: Subscription;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private apiService: ApiService,
    private wsService: WebSocketService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      this.jobId = params['jobId'];
      if (this.jobId) {
        this.loadExecution();
        this.loadLogs();
        this.startAutoRefresh();
      }
    });
  }

  ngOnDestroy(): void {
    this.refreshSubscription?.unsubscribe();
  }

  loadExecution(): void {
    this.apiService.getExecutionDetails(this.jobId).subscribe({
      next: (response: any) => {
        if (response.success && response.data) {
          this.execution = response.data;
        }
      },
      error: (error: any) => {
        console.error('Error loading execution:', error);
        this.snackBar.open('Error loading execution details', 'Close', { duration: 3000 });
      }
    });
  }

  loadLogs(): void {
    this.apiService.getExecutionLogs(this.jobId).subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.logs = response.data;
        }
      },
      error: (error) => {
        console.error('Error loading logs:', error);
      }
    });
  }

  startAutoRefresh(): void {
    this.refreshSubscription = interval(5000).subscribe(() => {
      if (this.execution?.status === 'RUNNING') {
        this.loadExecution();
        this.loadLogs();
      }
    });
  }

  refresh(): void {
    this.loadExecution();
    this.loadLogs();
  }

  refreshLogs(): void {
    this.loadLogs();
  }

  cancelExecution(): void {
    if (confirm('Are you sure you want to cancel this execution?')) {
      this.apiService.cancelExecution(this.jobId).subscribe({
        next: (response) => {
          if (response.success) {
            this.snackBar.open('Execution cancelled', 'Close', { duration: 3000 });
            this.loadExecution();
          }
        },
        error: (error) => {
          this.snackBar.open('Cancel failed: ' + error.error?.message, 'Close', { duration: 5000 });
        }
      });
    }
  }

  retryExecution(): void {
    this.apiService.retryExecution(this.jobId).subscribe({
      next: (response) => {
        if (response.success) {
          this.snackBar.open('Execution restarted', 'Close', { duration: 3000 });
          this.loadExecution();
        }
      },
      error: (error) => {
        this.snackBar.open('Retry failed: ' + error.error?.message, 'Close', { duration: 5000 });
      }
    });
  }

  formatDuration(milliseconds: number | undefined): string {
    if (!milliseconds) return '-';
    const seconds = Math.floor(milliseconds / 1000);
    const minutes = Math.floor(seconds / 60);
    const hours = Math.floor(minutes / 60);

    if (hours > 0) {
      return `${hours}h ${minutes % 60}m ${seconds % 60}s`;
    } else if (minutes > 0) {
      return `${minutes}m ${seconds % 60}s`;
    } else {
      return `${seconds}s`;
    }
  }

  formatResult(result: any): string {
    if (typeof result === 'string') {
      return result;
    }
    return JSON.stringify(result, null, 2);
  }

  getStatusIcon(): string {
    switch (this.execution?.status) {
      case 'RUNNING': return 'play_circle';
      case 'COMPLETED': return 'check_circle';
      case 'FAILED': return 'error';
      case 'PENDING': return 'schedule';
      default: return 'help';
    }
  }

  goBack(): void {
    this.router.navigate(['/executions']);
  }
}
