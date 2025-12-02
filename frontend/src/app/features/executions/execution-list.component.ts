import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatChipsModule } from '@angular/material/chips';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { ApiService } from '../../core/services/api.service';
import { WebSocketService } from '../../core/services/websocket.service';
import { Subscription, interval } from 'rxjs';
import { switchMap } from 'rxjs/operators';

interface Execution {
  jobId: string;
  playbookName: string;
  status: string;
  approvalStatus: string;
  startTime: string;
  endTime?: string;
  duration?: number;
  progress: number;
  targetServers: string[];
}

@Component({
  selector: 'app-execution-list',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatTableModule,
    MatChipsModule,
    MatProgressSpinnerModule,
    MatProgressBarModule,
    MatTooltipModule,
    MatSnackBarModule
  ],
  template: `
    <div class="execution-list-container">
      <div class="header">
        <div>
          <h1>Executions</h1>
          <p class="subtitle">Monitor and manage playbook executions</p>
        </div>
        <div class="header-actions">
          <button mat-icon-button (click)="refresh()" matTooltip="Refresh">
            <mat-icon>refresh</mat-icon>
          </button>
          <button mat-raised-button color="primary" (click)="newExecution()">
            <mat-icon>play_circle</mat-icon>
            New Execution
          </button>
        </div>
      </div>

      <!-- Statistics Cards -->
      <div class="stats-row">
        <mat-card class="stat-card running">
          <mat-icon>play_circle</mat-icon>
          <div>
            <h3>{{ runningCount }}</h3>
            <p>Running</p>
          </div>
        </mat-card>

        <mat-card class="stat-card pending">
          <mat-icon>schedule</mat-icon>
          <div>
            <h3>{{ pendingCount }}</h3>
            <p>Pending Approval</p>
          </div>
        </mat-card>

        <mat-card class="stat-card completed">
          <mat-icon>check_circle</mat-icon>
          <div>
            <h3>{{ completedCount }}</h3>
            <p>Completed</p>
          </div>
        </mat-card>

        <mat-card class="stat-card failed">
          <mat-icon>error</mat-icon>
          <div>
            <h3>{{ failedCount }}</h3>
            <p>Failed</p>
          </div>
        </mat-card>
      </div>

      <mat-card *ngIf="loading" class="loading-card">
        <mat-spinner></mat-spinner>
      </mat-card>

      <mat-card *ngIf="!loading" class="executions-card">
        <table mat-table [dataSource]="executions" class="executions-table">
          <!-- Job ID Column -->
          <ng-container matColumnDef="jobId">
            <th mat-header-cell *matHeaderCellDef>Job ID</th>
            <td mat-cell *matCellDef="let execution">
              <span class="job-id">{{ execution.jobId }}</span>
            </td>
          </ng-container>

          <!-- Playbook Column -->
          <ng-container matColumnDef="playbook">
            <th mat-header-cell *matHeaderCellDef>Playbook</th>
            <td mat-cell *matCellDef="let execution">{{ execution.playbookName }}</td>
          </ng-container>

          <!-- Status Column -->
          <ng-container matColumnDef="status">
            <th mat-header-cell *matHeaderCellDef>Status</th>
            <td mat-cell *matCellDef="let execution">
              <div class="status-container">
                <mat-chip [class]="'status-chip ' + execution.status.toLowerCase()">
                  {{ execution.status }}
                </mat-chip>
                <mat-progress-bar
                  *ngIf="execution.status === 'RUNNING'"
                  mode="determinate"
                  [value]="execution.progress"
                  class="progress-bar"
                ></mat-progress-bar>
              </div>
            </td>
          </ng-container>

          <!-- Approval Column -->
          <ng-container matColumnDef="approval">
            <th mat-header-cell *matHeaderCellDef>Approval</th>
            <td mat-cell *matCellDef="let execution">
              <mat-chip
                *ngIf="execution.approvalStatus"
                [class]="'approval-chip ' + execution.approvalStatus.toLowerCase()"
              >
                {{ execution.approvalStatus }}
              </mat-chip>
            </td>
          </ng-container>

          <!-- Servers Column -->
          <ng-container matColumnDef="servers">
            <th mat-header-cell *matHeaderCellDef>Servers</th>
            <td mat-cell *matCellDef="let execution">
              <mat-chip class="server-count">
                {{ execution.targetServers?.length || 0 }} servers
              </mat-chip>
            </td>
          </ng-container>

          <!-- Started Column -->
          <ng-container matColumnDef="started">
            <th mat-header-cell *matHeaderCellDef>Started</th>
            <td mat-cell *matCellDef="let execution">
              {{ execution.startTime | date:'short' }}
            </td>
          </ng-container>

          <!-- Duration Column -->
          <ng-container matColumnDef="duration">
            <th mat-header-cell *matHeaderCellDef>Duration</th>
            <td mat-cell *matCellDef="let execution">
              {{ formatDuration(execution.duration) }}
            </td>
          </ng-container>

          <!-- Actions Column -->
          <ng-container matColumnDef="actions">
            <th mat-header-cell *matHeaderCellDef>Actions</th>
            <td mat-cell *matCellDef="let execution">
              <button
                mat-icon-button
                (click)="viewExecution(execution.jobId)"
                matTooltip="View Details"
              >
                <mat-icon>visibility</mat-icon>
              </button>
              <button
                mat-icon-button
                *ngIf="execution.status === 'RUNNING'"
                (click)="cancelExecution(execution.jobId)"
                matTooltip="Cancel"
                class="danger-btn"
              >
                <mat-icon>stop</mat-icon>
              </button>
              <button
                mat-icon-button
                *ngIf="execution.status === 'FAILED'"
                (click)="retryExecution(execution.jobId)"
                matTooltip="Retry"
              >
                <mat-icon>replay</mat-icon>
              </button>
              <button
                mat-icon-button
                *ngIf="execution.approvalStatus === 'PENDING'"
                (click)="approveExecution(execution.jobId)"
                matTooltip="Approve"
                class="success-btn"
              >
                <mat-icon>check</mat-icon>
              </button>
            </td>
          </ng-container>

          <tr mat-header-row *matHeaderRowDef="displayedColumns"></tr>
          <tr
            mat-row
            *matRowDef="let row; columns: displayedColumns;"
            class="execution-row"
            (click)="viewExecution(row.jobId)"
          ></tr>
        </table>

        <div *ngIf="executions.length === 0" class="no-data">
          <mat-icon>play_circle</mat-icon>
          <p>No executions found</p>
          <button mat-raised-button color="primary" (click)="newExecution()">
            <mat-icon>play_circle</mat-icon>
            Start Your First Execution
          </button>
        </div>
      </mat-card>
    </div>
  `,
  styles: [`
    .execution-list-container {
      padding: 24px;
      max-width: 1400px;
      margin: 0 auto;
    }

    .header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 24px;
    }

    .header h1 {
      font-size: 32px;
      font-weight: 500;
      margin: 0 0 8px 0;
      color: #333;
    }

    .subtitle {
      color: #666;
      margin: 0;
      font-size: 16px;
    }

    .header-actions {
      display: flex;
      gap: 12px;
      align-items: center;
    }

    .stats-row {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
      gap: 16px;
      margin-bottom: 24px;
    }

    .stat-card {
      display: flex;
      align-items: center;
      gap: 16px;
      padding: 20px;
    }

    .stat-card mat-icon {
      font-size: 40px;
      width: 40px;
      height: 40px;
    }

    .stat-card.running mat-icon { color: #2196f3; }
    .stat-card.pending mat-icon { color: #ff9800; }
    .stat-card.completed mat-icon { color: #4caf50; }
    .stat-card.failed mat-icon { color: #f44336; }

    .stat-card h3 {
      font-size: 28px;
      font-weight: 600;
      margin: 0;
      color: #333;
    }

    .stat-card p {
      margin: 0;
      color: #666;
      font-size: 14px;
    }

    .loading-card {
      display: flex;
      justify-content: center;
      align-items: center;
      padding: 48px;
    }

    .executions-card {
      overflow-x: auto;
    }

    .executions-table {
      width: 100%;
    }

    .execution-row {
      cursor: pointer;
      transition: background-color 0.2s;
    }

    .execution-row:hover {
      background-color: rgba(0, 0, 0, 0.04);
    }

    .job-id {
      font-family: monospace;
      font-size: 12px;
      color: #666;
    }

    .status-container {
      display: flex;
      flex-direction: column;
      gap: 8px;
    }

    .status-chip {
      font-size: 12px;
      min-height: 24px;
    }

    .status-chip.running { background-color: #2196f3; color: white; }
    .status-chip.completed { background-color: #4caf50; color: white; }
    .status-chip.failed { background-color: #f44336; color: white; }
    .status-chip.pending { background-color: #ff9800; color: white; }
    .status-chip.cancelled { background-color: #9e9e9e; color: white; }

    .approval-chip {
      font-size: 11px;
      min-height: 20px;
    }

    .approval-chip.pending { background-color: #ff9800; color: white; }
    .approval-chip.approved { background-color: #4caf50; color: white; }
    .approval-chip.rejected { background-color: #f44336; color: white; }

    .server-count {
      font-size: 11px;
      min-height: 20px;
      background-color: #e3f2fd;
      color: #1976d2;
    }

    .progress-bar {
      width: 100%;
      height: 4px;
    }

    .danger-btn {
      color: #f44336;
    }

    .success-btn {
      color: #4caf50;
    }

    .no-data {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 64px;
      color: #666;
    }

    .no-data mat-icon {
      font-size: 80px;
      width: 80px;
      height: 80px;
      margin-bottom: 24px;
      opacity: 0.5;
    }

    .no-data p {
      font-size: 18px;
      margin-bottom: 24px;
    }
  `]
})
export class ExecutionListComponent implements OnInit, OnDestroy {
  executions: Execution[] = [];
  displayedColumns: string[] = ['jobId', 'playbook', 'status', 'approval', 'servers', 'started', 'duration', 'actions'];
  loading = true;

  runningCount = 0;
  pendingCount = 0;
  completedCount = 0;
  failedCount = 0;

  private refreshSubscription?: Subscription;
  private wsSubscription?: Subscription;

  constructor(
    private apiService: ApiService,
    private wsService: WebSocketService,
    private router: Router,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.loadExecutions();
    this.connectWebSocket();

    // Auto-refresh every 10 seconds
    this.refreshSubscription = interval(10000)
      .pipe(switchMap(() => {
        return this.apiService.getExecutions();
      }))
      .subscribe({
        next: (response) => {
          if (response.success && response.data?.content) {
            this.updateExecutions(response.data.content);
          }
        }
      });
  }

  ngOnDestroy(): void {
    this.refreshSubscription?.unsubscribe();
    this.wsSubscription?.unsubscribe();
  }

  connectWebSocket(): void {
    if (!this.wsService.isConnected()) {
      this.wsService.connect().then(() => {
        this.subscribeToNotifications();
      }).catch(error => {
        console.error('WebSocket connection failed:', error);
      });
    } else {
      this.subscribeToNotifications();
    }
  }

  subscribeToNotifications(): void {
    this.wsSubscription = this.wsService.subscribeToNotifications().subscribe({
      next: (message) => {
        if (message.type === 'EXECUTION_UPDATE') {
          this.loadExecutions();
        }
      }
    });
  }

  loadExecutions(): void {
    this.loading = true;
    this.apiService.getExecutions(0, 50).subscribe({
      next: (response) => {
        if (response.success && response.data?.content) {
          this.updateExecutions(response.data.content);
        }
        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading executions:', error);
        this.loading = false;
        this.snackBar.open('Error loading executions', 'Close', { duration: 3000 });
      }
    });
  }

  updateExecutions(data: any[]): void {
    this.executions = data.map(exec => ({
      jobId: exec.jobId,
      playbookName: exec.playbook?.name || 'Unknown',
      status: exec.status,
      approvalStatus: exec.approvalStatus,
      startTime: exec.startTime,
      endTime: exec.endTime,
      duration: exec.duration,
      progress: exec.progress || 0,
      targetServers: exec.targetServers || []
    }));

    this.updateStatistics();
  }

  updateStatistics(): void {
    this.runningCount = this.executions.filter(e => e.status === 'RUNNING').length;
    this.pendingCount = this.executions.filter(e => e.approvalStatus === 'PENDING').length;
    this.completedCount = this.executions.filter(e => e.status === 'COMPLETED').length;
    this.failedCount = this.executions.filter(e => e.status === 'FAILED').length;
  }

  formatDuration(milliseconds: number | undefined): string {
    if (!milliseconds) return '-';
    const seconds = Math.floor(milliseconds / 1000);
    const minutes = Math.floor(seconds / 60);
    const hours = Math.floor(minutes / 60);

    if (hours > 0) {
      return `${hours}h ${minutes % 60}m`;
    } else if (minutes > 0) {
      return `${minutes}m ${seconds % 60}s`;
    } else {
      return `${seconds}s`;
    }
  }

  newExecution(): void {
    this.router.navigate(['/executions/new']);
  }

  viewExecution(jobId: string): void {
    this.router.navigate(['/executions', jobId]);
  }

  cancelExecution(jobId: string): void {
    if (confirm('Are you sure you want to cancel this execution?')) {
      this.apiService.cancelExecution(jobId).subscribe({
        next: (response) => {
          if (response.success) {
            this.snackBar.open('Execution cancelled', 'Close', { duration: 3000 });
            this.loadExecutions();
          }
        },
        error: (error) => {
          this.snackBar.open('Cancel failed: ' + error.error?.message, 'Close', { duration: 5000 });
        }
      });
    }
  }

  retryExecution(jobId: string): void {
    this.apiService.retryExecution(jobId).subscribe({
      next: (response) => {
        if (response.success) {
          this.snackBar.open('Execution restarted', 'Close', { duration: 3000 });
          this.loadExecutions();
        }
      },
      error: (error) => {
        this.snackBar.open('Retry failed: ' + error.error?.message, 'Close', { duration: 5000 });
      }
    });
  }

  approveExecution(jobId: string): void {
    this.apiService.approveExecution(jobId).subscribe({
      next: (response) => {
        if (response.success) {
          this.snackBar.open('Execution approved', 'Close', { duration: 3000 });
          this.loadExecutions();
        }
      },
      error: (error) => {
        this.snackBar.open('Approval failed: ' + error.error?.message, 'Close', { duration: 5000 });
      }
    });
  }

  refresh(): void {
    this.loadExecutions();
  }
}
