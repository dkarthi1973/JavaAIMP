import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatGridListModule } from '@angular/material/grid-list';
import { MatTableModule } from '@angular/material/table';
import { MatChipsModule } from '@angular/material/chips';
import { Router } from '@angular/router';
import { ApiService } from '../../core/services/api.service';
import { Subscription, interval } from 'rxjs';
import { switchMap } from 'rxjs/operators';

interface DashboardStats {
  totalServers: number;
  activeServers: number;
  totalPlaybooks: number;
  publishedPlaybooks: number;
  totalExecutions: number;
  runningExecutions: number;
  successRate: number;
  pendingApprovals: number;
}

interface RecentExecution {
  jobId: string;
  playbookName: string;
  status: string;
  startTime: string;
  duration: number;
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatIconModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    MatGridListModule,
    MatTableModule,
    MatChipsModule
  ],
  template: `
    <div class="dashboard-container">
      <div class="dashboard-header">
        <h1>Dashboard</h1>
        <p class="subtitle">Overview of your infrastructure management</p>
      </div>

      <div *ngIf="loading" class="loading-container">
        <mat-spinner></mat-spinner>
      </div>

      <div *ngIf="!loading" class="dashboard-content">
        <!-- Statistics Cards -->
        <div class="stats-grid">
          <mat-card class="stat-card">
            <div class="stat-icon servers">
              <mat-icon>dns</mat-icon>
            </div>
            <div class="stat-content">
              <h2>{{ stats.activeServers }}/{{ stats.totalServers }}</h2>
              <p>Active Servers</p>
            </div>
          </mat-card>

          <mat-card class="stat-card">
            <div class="stat-icon playbooks">
              <mat-icon>description</mat-icon>
            </div>
            <div class="stat-content">
              <h2>{{ stats.publishedPlaybooks }}/{{ stats.totalPlaybooks }}</h2>
              <p>Published Playbooks</p>
            </div>
          </mat-card>

          <mat-card class="stat-card">
            <div class="stat-icon executions">
              <mat-icon>play_circle</mat-icon>
            </div>
            <div class="stat-content">
              <h2>{{ stats.runningExecutions }}/{{ stats.totalExecutions }}</h2>
              <p>Running Executions</p>
            </div>
          </mat-card>

          <mat-card class="stat-card">
            <div class="stat-icon success">
              <mat-icon>trending_up</mat-icon>
            </div>
            <div class="stat-content">
              <h2>{{ stats.successRate }}%</h2>
              <p>Success Rate</p>
            </div>
          </mat-card>
        </div>

        <!-- Quick Actions -->
        <mat-card class="quick-actions-card">
          <mat-card-header>
            <mat-card-title>Quick Actions</mat-card-title>
          </mat-card-header>
          <mat-card-content>
            <div class="actions-grid">
              <button mat-raised-button color="primary" (click)="navigateToChat()">
                <mat-icon>chat</mat-icon>
                Chat with AI
              </button>
              <button mat-raised-button color="accent" (click)="navigateToPlaybooks()">
                <mat-icon>add</mat-icon>
                Generate Playbook
              </button>
              <button mat-raised-button (click)="navigateToServers()">
                <mat-icon>dns</mat-icon>
                Manage Servers
              </button>
              <button mat-raised-button (click)="navigateToExecutions()">
                <mat-icon>play_circle</mat-icon>
                View Executions
              </button>
            </div>
          </mat-card-content>
        </mat-card>

        <!-- Pending Approvals Alert -->
        <mat-card *ngIf="stats.pendingApprovals > 0" class="alert-card">
          <mat-card-content>
            <div class="alert-content">
              <mat-icon class="alert-icon">warning</mat-icon>
              <div>
                <h3>Pending Approvals</h3>
                <p>You have {{ stats.pendingApprovals }} execution(s) waiting for approval</p>
              </div>
              <button mat-raised-button color="warn" (click)="navigateToExecutions()">
                Review
              </button>
            </div>
          </mat-card-content>
        </mat-card>

        <!-- Recent Executions -->
        <mat-card class="recent-executions-card">
          <mat-card-header>
            <mat-card-title>Recent Executions</mat-card-title>
          </mat-card-header>
          <mat-card-content>
            <table mat-table [dataSource]="recentExecutions" class="executions-table">
              <!-- Job ID Column -->
              <ng-container matColumnDef="jobId">
                <th mat-header-cell *matHeaderCellDef>Job ID</th>
                <td mat-cell *matCellDef="let execution">{{ execution.jobId }}</td>
              </ng-container>

              <!-- Playbook Name Column -->
              <ng-container matColumnDef="playbookName">
                <th mat-header-cell *matHeaderCellDef>Playbook</th>
                <td mat-cell *matCellDef="let execution">{{ execution.playbookName }}</td>
              </ng-container>

              <!-- Status Column -->
              <ng-container matColumnDef="status">
                <th mat-header-cell *matHeaderCellDef>Status</th>
                <td mat-cell *matCellDef="let execution">
                  <mat-chip [class]="'status-chip ' + execution.status.toLowerCase()">
                    {{ execution.status }}
                  </mat-chip>
                </td>
              </ng-container>

              <!-- Start Time Column -->
              <ng-container matColumnDef="startTime">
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
                  <button mat-icon-button (click)="viewExecution(execution.jobId)">
                    <mat-icon>visibility</mat-icon>
                  </button>
                </td>
              </ng-container>

              <tr mat-header-row *matHeaderRowDef="displayedColumns"></tr>
              <tr mat-row *matRowDef="let row; columns: displayedColumns;"></tr>
            </table>

            <div *ngIf="recentExecutions.length === 0" class="no-data">
              <mat-icon>info</mat-icon>
              <p>No recent executions</p>
            </div>
          </mat-card-content>
        </mat-card>
      </div>
    </div>
  `,
  styles: [`
    .dashboard-container {
      padding: 24px;
      max-width: 1400px;
      margin: 0 auto;
    }

    .dashboard-header {
      margin-bottom: 32px;
    }

    .dashboard-header h1 {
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

    .loading-container {
      display: flex;
      justify-content: center;
      align-items: center;
      min-height: 400px;
    }

    .stats-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
      gap: 24px;
      margin-bottom: 24px;
    }

    .stat-card {
      display: flex;
      align-items: center;
      padding: 24px;
      transition: transform 0.2s, box-shadow 0.2s;
    }

    .stat-card:hover {
      transform: translateY(-4px);
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
    }

    .stat-icon {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 64px;
      height: 64px;
      border-radius: 12px;
      margin-right: 20px;
    }

    .stat-icon mat-icon {
      font-size: 32px;
      width: 32px;
      height: 32px;
      color: white;
    }

    .stat-icon.servers { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
    .stat-icon.playbooks { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
    .stat-icon.executions { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
    .stat-icon.success { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); }

    .stat-content h2 {
      font-size: 32px;
      font-weight: 600;
      margin: 0 0 4px 0;
      color: #333;
    }

    .stat-content p {
      margin: 0;
      color: #666;
      font-size: 14px;
    }

    .quick-actions-card {
      margin-bottom: 24px;
    }

    .actions-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
      gap: 16px;
      margin-top: 16px;
    }

    .actions-grid button {
      height: 56px;
      font-size: 16px;
    }

    .actions-grid button mat-icon {
      margin-right: 8px;
    }

    .alert-card {
      margin-bottom: 24px;
      background-color: #fff3cd;
      border-left: 4px solid #ffc107;
    }

    .alert-content {
      display: flex;
      align-items: center;
      gap: 16px;
    }

    .alert-icon {
      font-size: 48px;
      width: 48px;
      height: 48px;
      color: #ffc107;
    }

    .alert-content > div {
      flex: 1;
    }

    .alert-content h3 {
      margin: 0 0 4px 0;
      font-size: 18px;
      color: #333;
    }

    .alert-content p {
      margin: 0;
      color: #666;
    }

    .recent-executions-card {
      margin-bottom: 24px;
    }

    .executions-table {
      width: 100%;
      margin-top: 16px;
    }

    .status-chip {
      font-size: 12px;
      min-height: 24px;
    }

    .status-chip.completed { background-color: #4caf50; color: white; }
    .status-chip.running { background-color: #2196f3; color: white; }
    .status-chip.failed { background-color: #f44336; color: white; }
    .status-chip.pending { background-color: #ff9800; color: white; }
    .status-chip.cancelled { background-color: #9e9e9e; color: white; }

    .no-data {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 48px;
      color: #666;
    }

    .no-data mat-icon {
      font-size: 64px;
      width: 64px;
      height: 64px;
      margin-bottom: 16px;
      opacity: 0.5;
    }
  `]
})
export class DashboardComponent implements OnInit, OnDestroy {
  loading = true;
  stats: DashboardStats = {
    totalServers: 0,
    activeServers: 0,
    totalPlaybooks: 0,
    publishedPlaybooks: 0,
    totalExecutions: 0,
    runningExecutions: 0,
    successRate: 0,
    pendingApprovals: 0
  };

  recentExecutions: RecentExecution[] = [];
  displayedColumns: string[] = ['jobId', 'playbookName', 'status', 'startTime', 'duration', 'actions'];

  private refreshSubscription?: Subscription;

  constructor(
    private apiService: ApiService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadDashboardData();

    // Auto-refresh every 30 seconds
    this.refreshSubscription = interval(30000)
      .pipe(switchMap(() => this.loadDashboardData()))
      .subscribe();
  }

  ngOnDestroy(): void {
    this.refreshSubscription?.unsubscribe();
  }

  loadDashboardData(): Promise<void> {
    this.loading = true;

    return Promise.all([
      this.loadStatistics(),
      this.loadRecentExecutions()
    ]).then(() => {
      this.loading = false;
    }).catch(error => {
      console.error('Error loading dashboard data:', error);
      this.loading = false;
    });
  }

  private loadStatistics(): Promise<void> {
    return new Promise((resolve, reject) => {
      Promise.all([
        this.apiService.getPlaybookStatistics().toPromise(),
        this.apiService.getExecutionStatistics().toPromise()
      ]).then(([playbookStats, executionStats]) => {
        if (playbookStats?.success && playbookStats.data) {
          this.stats.totalPlaybooks = playbookStats.data.totalPlaybooks || 0;
          this.stats.publishedPlaybooks = playbookStats.data.publishedPlaybooks || 0;
        }
        if (executionStats?.success && executionStats.data) {
          this.stats.totalExecutions = executionStats.data.totalExecutions || 0;
          this.stats.runningExecutions = executionStats.data.runningExecutions || 0;
          this.stats.successRate = executionStats.data.successRate || 0;
          this.stats.pendingApprovals = executionStats.data.pendingApprovals || 0;
        }
        // Mock server data (would come from API)
        this.stats.totalServers = 25;
        this.stats.activeServers = 23;
        resolve();
      }).catch(reject);
    });
  }

  private loadRecentExecutions(): Promise<void> {
    return new Promise((resolve, reject) => {
      this.apiService.getExecutions(0, 5).subscribe({
        next: (response) => {
          if (response.success && response.data?.content) {
            this.recentExecutions = response.data.content.map((exec: any) => ({
              jobId: exec.jobId,
              playbookName: exec.playbook?.name || 'Unknown',
              status: exec.status,
              startTime: exec.startTime,
              duration: exec.duration || 0
            }));
          }
          resolve();
        },
        error: (error) => {
          console.error('Error loading recent executions:', error);
          reject(error);
        }
      });
    });
  }

  formatDuration(milliseconds: number): string {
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

  navigateToChat(): void {
    this.router.navigate(['/chat']);
  }

  navigateToPlaybooks(): void {
    this.router.navigate(['/playbooks']);
  }

  navigateToServers(): void {
    this.router.navigate(['/servers']);
  }

  navigateToExecutions(): void {
    this.router.navigate(['/executions']);
  }

  viewExecution(jobId: string): void {
    this.router.navigate(['/executions', jobId]);
  }
}
