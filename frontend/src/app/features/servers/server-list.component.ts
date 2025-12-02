import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatChipsModule } from '@angular/material/chips';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { ApiService } from '../../core/services/api.service';

interface Server {
  id: number;
  hostname: string;
  ipAddress: string;
  platform: string;
  osVersion: string;
  environment: string;
  status: string;
  lastHealthCheck?: string;
}

@Component({
  selector: 'app-server-list',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatTableModule,
    MatChipsModule,
    MatProgressSpinnerModule,
    MatSnackBarModule,
    MatTooltipModule
  ],
  template: `
    <div class="server-list-container">
      <div class="header">
        <div>
          <h1>Servers</h1>
          <p class="subtitle">Manage your infrastructure servers</p>
        </div>
        <div class="header-actions">
          <button mat-icon-button (click)="refresh()" matTooltip="Refresh">
            <mat-icon>refresh</mat-icon>
          </button>
          <button mat-raised-button color="primary" (click)="addServer()">
            <mat-icon>add</mat-icon>
            Add Server
          </button>
        </div>
      </div>

      <!-- Statistics Cards -->
      <div class="stats-row">
        <mat-card class="stat-card">
          <mat-icon class="icon-linux">computer</mat-icon>
          <div>
            <h3>{{ linuxCount }}</h3>
            <p>Linux Servers</p>
          </div>
        </mat-card>

        <mat-card class="stat-card">
          <mat-icon class="icon-windows">desktop_windows</mat-icon>
          <div>
            <h3>{{ windowsCount }}</h3>
            <p>Windows Servers</p>
          </div>
        </mat-card>

        <mat-card class="stat-card">
          <mat-icon class="icon-active">check_circle</mat-icon>
          <div>
            <h3>{{ activeCount }}</h3>
            <p>Active</p>
          </div>
        </mat-card>

        <mat-card class="stat-card">
          <mat-icon class="icon-offline">error</mat-icon>
          <div>
            <h3>{{ offlineCount }}</h3>
            <p>Offline</p>
          </div>
        </mat-card>
      </div>

      <mat-card *ngIf="loading" class="loading-card">
        <mat-spinner></mat-spinner>
      </mat-card>

      <mat-card *ngIf="!loading" class="servers-card">
        <table mat-table [dataSource]="servers" class="servers-table">
          <!-- Hostname Column -->
          <ng-container matColumnDef="hostname">
            <th mat-header-cell *matHeaderCellDef>Hostname</th>
            <td mat-cell *matCellDef="let server">
              <strong>{{ server.hostname }}</strong>
            </td>
          </ng-container>

          <!-- IP Address Column -->
          <ng-container matColumnDef="ipAddress">
            <th mat-header-cell *matHeaderCellDef>IP Address</th>
            <td mat-cell *matCellDef="let server">
              <span class="ip-address">{{ server.ipAddress }}</span>
            </td>
          </ng-container>

          <!-- Platform Column -->
          <ng-container matColumnDef="platform">
            <th mat-header-cell *matHeaderCellDef>Platform</th>
            <td mat-cell *matCellDef="let server">
              <mat-chip [class]="'platform-chip ' + server.platform.toLowerCase()">
                <mat-icon>{{ server.platform === 'LINUX' ? 'computer' : 'desktop_windows' }}</mat-icon>
                {{ server.platform }}
              </mat-chip>
            </td>
          </ng-container>

          <!-- OS Version Column -->
          <ng-container matColumnDef="osVersion">
            <th mat-header-cell *matHeaderCellDef>OS Version</th>
            <td mat-cell *matCellDef="let server">{{ server.osVersion || '-' }}</td>
          </ng-container>

          <!-- Environment Column -->
          <ng-container matColumnDef="environment">
            <th mat-header-cell *matHeaderCellDef>Environment</th>
            <td mat-cell *matCellDef="let server">
              <mat-chip [class]="'env-chip ' + server.environment.toLowerCase()">
                {{ server.environment }}
              </mat-chip>
            </td>
          </ng-container>

          <!-- Status Column -->
          <ng-container matColumnDef="status">
            <th mat-header-cell *matHeaderCellDef>Status</th>
            <td mat-cell *matCellDef="let server">
              <mat-chip [class]="'status-chip ' + server.status.toLowerCase()">
                {{ server.status }}
              </mat-chip>
            </td>
          </ng-container>

          <!-- Last Health Check Column -->
          <ng-container matColumnDef="lastCheck">
            <th mat-header-cell *matHeaderCellDef>Last Check</th>
            <td mat-cell *matCellDef="let server">
              {{ server.lastHealthCheck ? (server.lastHealthCheck | date:'short') : 'Never' }}
            </td>
          </ng-container>

          <!-- Actions Column -->
          <ng-container matColumnDef="actions">
            <th mat-header-cell *matHeaderCellDef>Actions</th>
            <td mat-cell *matCellDef="let server">
              <button
                mat-icon-button
                (click)="checkHealth(server.id)"
                matTooltip="Check Health"
              >
                <mat-icon>health_and_safety</mat-icon>
              </button>
              <button
                mat-icon-button
                (click)="editServer(server.id)"
                matTooltip="Edit"
              >
                <mat-icon>edit</mat-icon>
              </button>
              <button
                mat-icon-button
                (click)="deleteServer(server.id)"
                matTooltip="Delete"
                class="danger-btn"
              >
                <mat-icon>delete</mat-icon>
              </button>
            </td>
          </ng-container>

          <tr mat-header-row *matHeaderRowDef="displayedColumns"></tr>
          <tr mat-row *matRowDef="let row; columns: displayedColumns;" class="server-row"></tr>
        </table>

        <div *ngIf="servers.length === 0" class="no-data">
          <mat-icon>dns</mat-icon>
          <p>No servers found</p>
          <button mat-raised-button color="primary" (click)="addServer()">
            <mat-icon>add</mat-icon>
            Add Your First Server
          </button>
        </div>
      </mat-card>
    </div>
  `,
  styles: [`
    .server-list-container {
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

    .icon-linux { color: #ff9800; }
    .icon-windows { color: #2196f3; }
    .icon-active { color: #4caf50; }
    .icon-offline { color: #f44336; }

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

    .servers-card {
      overflow-x: auto;
    }

    .servers-table {
      width: 100%;
    }

    .server-row {
      transition: background-color 0.2s;
    }

    .server-row:hover {
      background-color: rgba(0, 0, 0, 0.04);
    }

    .ip-address {
      font-family: monospace;
      color: #666;
    }

    .platform-chip {
      font-size: 12px;
      min-height: 24px;
      display: flex;
      align-items: center;
      gap: 4px;
    }

    .platform-chip.linux {
      background-color: #fff3e0;
      color: #f57c00;
    }

    .platform-chip.windows {
      background-color: #e3f2fd;
      color: #1976d2;
    }

    .platform-chip mat-icon {
      font-size: 16px;
      width: 16px;
      height: 16px;
    }

    .env-chip {
      font-size: 12px;
      min-height: 24px;
    }

    .env-chip.dev { background-color: #e0f2f1; color: #00897b; }
    .env-chip.qa { background-color: #fff9c4; color: #f57f17; }
    .env-chip.uat { background-color: #f3e5f5; color: #7b1fa2; }
    .env-chip.prod { background-color: #ffebee; color: #c62828; }

    .status-chip {
      font-size: 12px;
      min-height: 24px;
    }

    .status-chip.active { background-color: #4caf50; color: white; }
    .status-chip.inactive { background-color: #9e9e9e; color: white; }
    .status-chip.offline { background-color: #f44336; color: white; }
    .status-chip.maintenance { background-color: #ff9800; color: white; }

    .danger-btn {
      color: #f44336;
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
export class ServerListComponent implements OnInit {
  servers: Server[] = [];
  displayedColumns: string[] = ['hostname', 'ipAddress', 'platform', 'osVersion', 'environment', 'status', 'lastCheck', 'actions'];
  loading = true;

  linuxCount = 0;
  windowsCount = 0;
  activeCount = 0;
  offlineCount = 0;

  constructor(
    private apiService: ApiService,
    private router: Router,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.loadServers();
  }

  loadServers(): void {
    this.loading = true;
    this.apiService.getServers().subscribe({
      next: (response) => {
        if (response.success && response.data?.content) {
          this.servers = response.data.content;
          this.updateStatistics();
        }
        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading servers:', error);
        this.loading = false;
        this.snackBar.open('Error loading servers', 'Close', { duration: 3000 });
      }
    });
  }

  updateStatistics(): void {
    this.linuxCount = this.servers.filter(s => s.platform === 'LINUX').length;
    this.windowsCount = this.servers.filter(s => s.platform === 'WINDOWS').length;
    this.activeCount = this.servers.filter(s => s.status === 'ACTIVE').length;
    this.offlineCount = this.servers.filter(s => s.status === 'OFFLINE').length;
  }

  addServer(): void {
    this.router.navigate(['/servers/new']);
  }

  editServer(id: number): void {
    this.router.navigate(['/servers', id]);
  }

  checkHealth(id: number): void {
    this.apiService.checkServerHealth(id).subscribe({
      next: (response) => {
        if (response.success) {
          this.snackBar.open('Health check initiated', 'Close', { duration: 3000 });
          this.loadServers();
        }
      },
      error: (error) => {
        this.snackBar.open('Health check failed: ' + error.error?.message, 'Close', { duration: 5000 });
      }
    });
  }

  deleteServer(id: number): void {
    if (confirm('Are you sure you want to delete this server?')) {
      this.apiService.deleteServer(id).subscribe({
        next: (response) => {
          if (response.success) {
            this.snackBar.open('Server deleted successfully', 'Close', { duration: 3000 });
            this.loadServers();
          }
        },
        error: (error) => {
          this.snackBar.open('Delete failed: ' + error.error?.message, 'Close', { duration: 5000 });
        }
      });
    }
  }

  refresh(): void {
    this.loadServers();
  }
}
