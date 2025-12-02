import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatChipsModule } from '@angular/material/chips';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatDialogModule, MatDialog } from '@angular/material/dialog';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatMenuModule } from '@angular/material/menu';
import { ApiService } from '../../core/services/api.service';

interface Playbook {
  id: number;
  name: string;
  description: string;
  playbookType: string;
  status: string;
  aiGenerated: boolean;
  createdAt: string;
  updatedAt: string;
}

@Component({
  selector: 'app-playbook-list',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatTableModule,
    MatChipsModule,
    MatProgressSpinnerModule,
    MatDialogModule,
    MatSnackBarModule,
    MatTooltipModule,
    MatMenuModule
  ],
  template: `
    <div class="playbook-list-container">
      <div class="header">
        <div>
          <h1>Playbooks</h1>
          <p class="subtitle">Manage your automation playbooks</p>
        </div>
        <div class="header-actions">
          <button mat-raised-button color="accent" (click)="generatePlaybook()">
            <mat-icon>auto_awesome</mat-icon>
            Generate with AI
          </button>
          <button mat-raised-button color="primary" (click)="createPlaybook()">
            <mat-icon>add</mat-icon>
            Create Manually
          </button>
        </div>
      </div>

      <mat-card *ngIf="loading" class="loading-card">
        <mat-spinner></mat-spinner>
      </mat-card>

      <mat-card *ngIf="!loading" class="playbooks-card">
        <table mat-table [dataSource]="playbooks" class="playbooks-table">
          <!-- Name Column -->
          <ng-container matColumnDef="name">
            <th mat-header-cell *matHeaderCellDef>Name</th>
            <td mat-cell *matCellDef="let playbook">
              <div class="name-cell">
                <strong>{{ playbook.name }}</strong>
                <mat-icon *ngIf="playbook.aiGenerated"
                          class="ai-badge"
                          matTooltip="AI Generated">
                  auto_awesome
                </mat-icon>
              </div>
            </td>
          </ng-container>

          <!-- Description Column -->
          <ng-container matColumnDef="description">
            <th mat-header-cell *matHeaderCellDef>Description</th>
            <td mat-cell *matCellDef="let playbook">
              {{ playbook.description || '-' }}
            </td>
          </ng-container>

          <!-- Type Column -->
          <ng-container matColumnDef="type">
            <th mat-header-cell *matHeaderCellDef>Type</th>
            <td mat-cell *matCellDef="let playbook">
              <mat-chip class="type-chip">{{ playbook.playbookType }}</mat-chip>
            </td>
          </ng-container>

          <!-- Status Column -->
          <ng-container matColumnDef="status">
            <th mat-header-cell *matHeaderCellDef>Status</th>
            <td mat-cell *matCellDef="let playbook">
              <mat-chip [class]="'status-chip ' + playbook.status.toLowerCase()">
                {{ playbook.status }}
              </mat-chip>
            </td>
          </ng-container>

          <!-- Updated Column -->
          <ng-container matColumnDef="updated">
            <th mat-header-cell *matHeaderCellDef>Last Updated</th>
            <td mat-cell *matCellDef="let playbook">
              {{ playbook.updatedAt | date:'short' }}
            </td>
          </ng-container>

          <!-- Actions Column -->
          <ng-container matColumnDef="actions">
            <th mat-header-cell *matHeaderCellDef>Actions</th>
            <td mat-cell *matCellDef="let playbook">
              <button mat-icon-button [matMenuTriggerFor]="menu" matTooltip="Actions">
                <mat-icon>more_vert</mat-icon>
              </button>
              <mat-menu #menu="matMenu">
                <button mat-menu-item (click)="viewPlaybook(playbook.id)">
                  <mat-icon>visibility</mat-icon>
                  <span>View</span>
                </button>
                <button mat-menu-item (click)="editPlaybook(playbook.id)">
                  <mat-icon>edit</mat-icon>
                  <span>Edit</span>
                </button>
                <button mat-menu-item (click)="validatePlaybook(playbook.id)">
                  <mat-icon>check_circle</mat-icon>
                  <span>Validate</span>
                </button>
                <button mat-menu-item
                        (click)="publishPlaybook(playbook.id)"
                        [disabled]="playbook.status === 'PUBLISHED'">
                  <mat-icon>publish</mat-icon>
                  <span>Publish</span>
                </button>
                <button mat-menu-item (click)="clonePlaybook(playbook.id)">
                  <mat-icon>content_copy</mat-icon>
                  <span>Clone</span>
                </button>
                <button mat-menu-item (click)="deletePlaybook(playbook.id)" class="danger">
                  <mat-icon>delete</mat-icon>
                  <span>Delete</span>
                </button>
              </mat-menu>
            </td>
          </ng-container>

          <tr mat-header-row *matHeaderRowDef="displayedColumns"></tr>
          <tr mat-row *matRowDef="let row; columns: displayedColumns;" class="playbook-row"></tr>
        </table>

        <div *ngIf="playbooks.length === 0" class="no-data">
          <mat-icon>description</mat-icon>
          <p>No playbooks found</p>
          <button mat-raised-button color="primary" (click)="generatePlaybook()">
            <mat-icon>auto_awesome</mat-icon>
            Generate Your First Playbook
          </button>
        </div>
      </mat-card>
    </div>
  `,
  styles: [`
    .playbook-list-container {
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
    }

    .header-actions button mat-icon {
      margin-right: 8px;
    }

    .loading-card {
      display: flex;
      justify-content: center;
      align-items: center;
      padding: 48px;
    }

    .playbooks-card {
      overflow-x: auto;
    }

    .playbooks-table {
      width: 100%;
    }

    .playbook-row {
      cursor: pointer;
      transition: background-color 0.2s;
    }

    .playbook-row:hover {
      background-color: rgba(0, 0, 0, 0.04);
    }

    .name-cell {
      display: flex;
      align-items: center;
      gap: 8px;
    }

    .ai-badge {
      font-size: 18px;
      width: 18px;
      height: 18px;
      color: #667eea;
    }

    .type-chip {
      font-size: 12px;
      min-height: 24px;
      background-color: #e3f2fd;
      color: #1976d2;
    }

    .status-chip {
      font-size: 12px;
      min-height: 24px;
    }

    .status-chip.draft { background-color: #ffa726; color: white; }
    .status-chip.validated { background-color: #66bb6a; color: white; }
    .status-chip.published { background-color: #42a5f5; color: white; }
    .status-chip.archived { background-color: #bdbdbd; color: white; }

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

    .danger {
      color: #f44336;
    }
  `]
})
export class PlaybookListComponent implements OnInit {
  playbooks: Playbook[] = [];
  displayedColumns: string[] = ['name', 'description', 'type', 'status', 'updated', 'actions'];
  loading = true;

  constructor(
    private apiService: ApiService,
    private router: Router,
    private dialog: MatDialog,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.loadPlaybooks();
  }

  loadPlaybooks(): void {
    this.loading = true;
    this.apiService.getPlaybooks().subscribe({
      next: (response) => {
        if (response.success && response.data?.content) {
          this.playbooks = response.data.content;
        }
        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading playbooks:', error);
        this.loading = false;
        this.snackBar.open('Error loading playbooks', 'Close', { duration: 3000 });
      }
    });
  }

  generatePlaybook(): void {
    this.router.navigate(['/playbooks/generate']);
  }

  createPlaybook(): void {
    this.router.navigate(['/playbooks/new']);
  }

  viewPlaybook(id: number): void {
    this.router.navigate(['/playbooks', id]);
  }

  editPlaybook(id: number): void {
    this.router.navigate(['/playbooks', id, 'edit']);
  }

  validatePlaybook(id: number): void {
    this.apiService.validatePlaybook(id).subscribe({
      next: (response) => {
        if (response.success) {
          this.snackBar.open('Playbook validated successfully', 'Close', { duration: 3000 });
          this.loadPlaybooks();
        }
      },
      error: (error) => {
        this.snackBar.open('Validation failed: ' + error.error?.message, 'Close', { duration: 5000 });
      }
    });
  }

  publishPlaybook(id: number): void {
    this.apiService.publishPlaybook(id).subscribe({
      next: (response) => {
        if (response.success) {
          this.snackBar.open('Playbook published successfully', 'Close', { duration: 3000 });
          this.loadPlaybooks();
        }
      },
      error: (error) => {
        this.snackBar.open('Publish failed: ' + error.error?.message, 'Close', { duration: 5000 });
      }
    });
  }

  clonePlaybook(id: number): void {
    this.apiService.clonePlaybook(id).subscribe({
      next: (response) => {
        if (response.success) {
          this.snackBar.open('Playbook cloned successfully', 'Close', { duration: 3000 });
          this.loadPlaybooks();
        }
      },
      error: (error) => {
        this.snackBar.open('Clone failed: ' + error.error?.message, 'Close', { duration: 5000 });
      }
    });
  }

  deletePlaybook(id: number): void {
    if (confirm('Are you sure you want to delete this playbook?')) {
      this.apiService.deletePlaybook(id).subscribe({
        next: (response) => {
          if (response.success) {
            this.snackBar.open('Playbook deleted successfully', 'Close', { duration: 3000 });
            this.loadPlaybooks();
          }
        },
        error: (error) => {
          this.snackBar.open('Delete failed: ' + error.error?.message, 'Close', { duration: 5000 });
        }
      });
    }
  }
}
