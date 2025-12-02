import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatChipsModule } from '@angular/material/chips';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { ApiService } from '../../core/services/api.service';

interface Workflow {
  id: number;
  name: string;
  description: string;
  status: string;
  stepCount: number;
  createdAt: string;
}

@Component({
  selector: 'app-workflow-list',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatTableModule,
    MatChipsModule,
    MatProgressSpinnerModule,
    MatSnackBarModule
  ],
  template: `
    <div class="workflow-list-container">
      <div class="header">
        <div>
          <h1>Workflows</h1>
          <p class="subtitle">Manage multi-step automation workflows</p>
        </div>
        <button mat-raised-button color="primary" (click)="createWorkflow()">
          <mat-icon>add</mat-icon>
          Create Workflow
        </button>
      </div>

      <mat-card *ngIf="loading" class="loading-card">
        <mat-spinner></mat-spinner>
      </mat-card>

      <mat-card *ngIf="!loading" class="workflows-card">
        <table mat-table [dataSource]="workflows" class="workflows-table">
          <ng-container matColumnDef="name">
            <th mat-header-cell *matHeaderCellDef>Name</th>
            <td mat-cell *matCellDef="let workflow">
              <strong>{{ workflow.name }}</strong>
            </td>
          </ng-container>

          <ng-container matColumnDef="description">
            <th mat-header-cell *matHeaderCellDef>Description</th>
            <td mat-cell *matCellDef="let workflow">{{ workflow.description }}</td>
          </ng-container>

          <ng-container matColumnDef="steps">
            <th mat-header-cell *matHeaderCellDef>Steps</th>
            <td mat-cell *matCellDef="let workflow">
              <mat-chip class="step-chip">{{ workflow.stepCount }} steps</mat-chip>
            </td>
          </ng-container>

          <ng-container matColumnDef="status">
            <th mat-header-cell *matHeaderCellDef>Status</th>
            <td mat-cell *matCellDef="let workflow">
              <mat-chip [class]="'status-chip ' + workflow.status.toLowerCase()">
                {{ workflow.status }}
              </mat-chip>
            </td>
          </ng-container>

          <ng-container matColumnDef="created">
            <th mat-header-cell *matHeaderCellDef>Created</th>
            <td mat-cell *matCellDef="let workflow">
              {{ workflow.createdAt | date:'short' }}
            </td>
          </ng-container>

          <ng-container matColumnDef="actions">
            <th mat-header-cell *matHeaderCellDef>Actions</th>
            <td mat-cell *matCellDef="let workflow">
              <button mat-icon-button (click)="editWorkflow(workflow.id)">
                <mat-icon>edit</mat-icon>
              </button>
              <button mat-icon-button (click)="deleteWorkflow(workflow.id)" class="danger-btn">
                <mat-icon>delete</mat-icon>
              </button>
            </td>
          </ng-container>

          <tr mat-header-row *matHeaderRowDef="displayedColumns"></tr>
          <tr mat-row *matRowDef="let row; columns: displayedColumns;" class="workflow-row"></tr>
        </table>

        <div *ngIf="workflows.length === 0" class="no-data">
          <mat-icon>account_tree</mat-icon>
          <p>No workflows found</p>
          <button mat-raised-button color="primary" (click)="createWorkflow()">
            <mat-icon>add</mat-icon>
            Create Your First Workflow
          </button>
        </div>
      </mat-card>
    </div>
  `,
  styles: [`
    .workflow-list-container {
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
    }

    .subtitle {
      color: #666;
      margin: 0;
      font-size: 16px;
    }

    .loading-card {
      display: flex;
      justify-content: center;
      padding: 48px;
    }

    .workflows-table {
      width: 100%;
    }

    .workflow-row {
      transition: background-color 0.2s;
    }

    .workflow-row:hover {
      background-color: rgba(0, 0, 0, 0.04);
    }

    .step-chip {
      font-size: 11px;
      min-height: 20px;
    }

    .status-chip {
      font-size: 12px;
      min-height: 24px;
    }

    .status-chip.active { background-color: #4caf50; color: white; }
    .status-chip.inactive { background-color: #9e9e9e; color: white; }

    .danger-btn {
      color: #f44336;
    }

    .no-data {
      display: flex;
      flex-direction: column;
      align-items: center;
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
  `]
})
export class WorkflowListComponent implements OnInit {
  workflows: Workflow[] = [];
  displayedColumns: string[] = ['name', 'description', 'steps', 'status', 'created', 'actions'];
  loading = true;

  constructor(
    private apiService: ApiService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.loadWorkflows();
  }

  loadWorkflows(): void {
    this.loading = true;
    this.apiService.getWorkflows().subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.workflows = response.data;
        }
        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading workflows:', error);
        this.loading = false;
        this.snackBar.open('Error loading workflows', 'Close', { duration: 3000 });
      }
    });
  }

  createWorkflow(): void {
    this.snackBar.open('Workflow creation not implemented yet', 'Close', { duration: 3000 });
  }

  editWorkflow(id: number): void {
    this.snackBar.open('Workflow editing not implemented yet', 'Close', { duration: 3000 });
  }

  deleteWorkflow(id: number): void {
    if (confirm('Are you sure you want to delete this workflow?')) {
      this.apiService.deleteWorkflow(id).subscribe({
        next: (response) => {
          if (response.success) {
            this.snackBar.open('Workflow deleted', 'Close', { duration: 3000 });
            this.loadWorkflows();
          }
        },
        error: (error) => {
          this.snackBar.open('Delete failed: ' + error.error?.message, 'Close', { duration: 5000 });
        }
      });
    }
  }
}
