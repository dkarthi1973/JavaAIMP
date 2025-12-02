import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatChipsModule } from '@angular/material/chips';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatStepperModule } from '@angular/material/stepper';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { ApiService } from '../../core/services/api.service';

@Component({
  selector: 'app-execution-new',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatCheckboxModule,
    MatChipsModule,
    MatProgressSpinnerModule,
    MatStepperModule,
    MatSnackBarModule
  ],
  template: `
    <div class="execution-new-container">
      <div class="header">
        <button mat-icon-button (click)="goBack()">
          <mat-icon>arrow_back</mat-icon>
        </button>
        <div>
          <h1>New Execution</h1>
          <p class="subtitle">Configure and start a new playbook execution</p>
        </div>
      </div>

      <mat-card>
        <mat-card-content>
          <mat-stepper linear #stepper>
            <!-- Step 1: Select Playbook -->
            <mat-step [completed]="selectedPlaybook !== null">
              <ng-template matStepLabel>Select Playbook</ng-template>
              <div class="step-content">
                <h3>Choose a playbook to execute</h3>

                <mat-form-field appearance="outline" class="full-width">
                  <mat-label>Playbook</mat-label>
                  <mat-select [(ngModel)]="selectedPlaybook" (selectionChange)="onPlaybookSelected()">
                    <mat-option *ngFor="let playbook of playbooks" [value]="playbook">
                      {{ playbook.name }} - {{ playbook.playbookType }}
                    </mat-option>
                  </mat-select>
                </mat-form-field>

                <div *ngIf="selectedPlaybook" class="playbook-info">
                  <h4>{{ selectedPlaybook.name }}</h4>
                  <p>{{ selectedPlaybook.description }}</p>
                  <mat-chip-listbox>
                    <mat-chip>{{ selectedPlaybook.playbookType }}</mat-chip>
                    <mat-chip [class]="'status-' + selectedPlaybook.status.toLowerCase()">
                      {{ selectedPlaybook.status }}
                    </mat-chip>
                  </mat-chip-listbox>
                </div>

                <div class="step-actions">
                  <button mat-raised-button color="primary" matStepperNext [disabled]="!selectedPlaybook">
                    Next
                  </button>
                </div>
              </div>
            </mat-step>

            <!-- Step 2: Select Servers -->
            <mat-step [completed]="selectedServers.length > 0">
              <ng-template matStepLabel>Select Servers</ng-template>
              <div class="step-content">
                <h3>Choose target servers</h3>

                <div class="servers-selection">
                  <mat-form-field appearance="outline" class="full-width">
                    <mat-label>Filter servers</mat-label>
                    <input matInput [(ngModel)]="serverFilter" placeholder="Search by hostname or IP">
                    <mat-icon matPrefix>search</mat-icon>
                  </mat-form-field>

                  <div class="servers-list">
                    <div
                      *ngFor="let server of getFilteredServers()"
                      class="server-item"
                      [class.selected]="isServerSelected(server)"
                    >
                      <mat-checkbox
                        [(ngModel)]="server.selected"
                        (change)="onServerToggle(server)"
                      >
                        <div class="server-details">
                          <strong>{{ server.hostname }}</strong>
                          <span class="server-ip">{{ server.ipAddress }}</span>
                          <mat-chip class="platform-chip">{{ server.platform }}</mat-chip>
                        </div>
                      </mat-checkbox>
                    </div>
                  </div>

                  <div class="selection-summary">
                    <strong>{{ selectedServers.length }}</strong> server(s) selected
                  </div>
                </div>

                <div class="step-actions">
                  <button mat-button matStepperPrevious>Back</button>
                  <button mat-raised-button color="primary" matStepperNext [disabled]="selectedServers.length === 0">
                    Next
                  </button>
                </div>
              </div>
            </mat-step>

            <!-- Step 3: Configure Variables -->
            <mat-step>
              <ng-template matStepLabel>Configure Variables</ng-template>
              <div class="step-content">
                <h3>Set execution variables (optional)</h3>

                <mat-form-field appearance="outline" class="full-width">
                  <mat-label>Variables (JSON)</mat-label>
                  <textarea
                    matInput
                    [(ngModel)]="variablesJson"
                    placeholder='{"key": "value"}'
                    rows="8"
                  ></textarea>
                  <mat-hint>Provide variables in JSON format</mat-hint>
                </mat-form-field>

                <button mat-button (click)="validateVariables()">
                  <mat-icon>check</mat-icon>
                  Validate JSON
                </button>

                <div class="step-actions">
                  <button mat-button matStepperPrevious>Back</button>
                  <button mat-raised-button color="primary" matStepperNext>
                    Next
                  </button>
                </div>
              </div>
            </mat-step>

            <!-- Step 4: Review & Execute -->
            <mat-step>
              <ng-template matStepLabel>Review & Execute</ng-template>
              <div class="step-content">
                <h3>Review execution configuration</h3>

                <div class="review-section">
                  <div class="review-item">
                    <label>Playbook</label>
                    <div>
                      <strong>{{ selectedPlaybook?.name }}</strong>
                      <p>{{ selectedPlaybook?.description }}</p>
                    </div>
                  </div>

                  <div class="review-item">
                    <label>Target Servers</label>
                    <div class="servers-chips">
                      <mat-chip *ngFor="let server of selectedServers">
                        {{ server.hostname }}
                      </mat-chip>
                    </div>
                  </div>

                  <div class="review-item" *ngIf="variablesJson && variablesJson !== '{}'">
                    <label>Variables</label>
                    <pre class="variables-preview">{{ variablesJson }}</pre>
                  </div>

                  <mat-checkbox [(ngModel)]="requireApproval" class="approval-checkbox">
                    Require approval before execution
                  </mat-checkbox>
                </div>

                <div class="step-actions">
                  <button mat-button matStepperPrevious>Back</button>
                  <button
                    mat-raised-button
                    color="accent"
                    (click)="startExecution()"
                    [disabled]="executing"
                  >
                    <mat-icon>play_circle</mat-icon>
                    {{ executing ? 'Starting...' : 'Start Execution' }}
                  </button>
                </div>
              </div>
            </mat-step>
          </mat-stepper>
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: [`
    .execution-new-container {
      padding: 24px;
      max-width: 1200px;
      margin: 0 auto;
    }

    .header {
      display: flex;
      align-items: flex-start;
      gap: 16px;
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

    .step-content {
      padding: 24px 0;
    }

    .step-content h3 {
      margin: 0 0 24px 0;
      color: #333;
      font-size: 20px;
      font-weight: 500;
    }

    .full-width {
      width: 100%;
      margin-bottom: 16px;
    }

    .playbook-info {
      padding: 20px;
      background-color: #f5f5f5;
      border-radius: 8px;
      margin-bottom: 24px;
    }

    .playbook-info h4 {
      margin: 0 0 8px 0;
      color: #333;
      font-size: 18px;
    }

    .playbook-info p {
      margin: 0 0 12px 0;
      color: #666;
    }

    .servers-selection {
      margin-bottom: 24px;
    }

    .servers-list {
      border: 1px solid #ddd;
      border-radius: 8px;
      max-height: 400px;
      overflow-y: auto;
      margin-bottom: 16px;
    }

    .server-item {
      padding: 16px;
      border-bottom: 1px solid #f0f0f0;
      transition: background-color 0.2s;
    }

    .server-item:last-child {
      border-bottom: none;
    }

    .server-item:hover {
      background-color: #f9f9f9;
    }

    .server-item.selected {
      background-color: #e3f2fd;
    }

    .server-details {
      display: flex;
      flex-direction: column;
      gap: 4px;
    }

    .server-details strong {
      font-size: 15px;
      color: #333;
    }

    .server-ip {
      font-size: 13px;
      color: #666;
      font-family: monospace;
    }

    .platform-chip {
      font-size: 11px;
      min-height: 20px;
      width: fit-content;
      margin-top: 4px;
    }

    .selection-summary {
      padding: 12px;
      background-color: #e3f2fd;
      border-radius: 4px;
      text-align: center;
      color: #1976d2;
    }

    .review-section {
      display: flex;
      flex-direction: column;
      gap: 24px;
      margin-bottom: 24px;
    }

    .review-item {
      display: flex;
      flex-direction: column;
      gap: 8px;
    }

    .review-item label {
      font-weight: 600;
      font-size: 13px;
      color: #666;
      text-transform: uppercase;
    }

    .review-item strong {
      font-size: 16px;
      color: #333;
    }

    .review-item p {
      margin: 4px 0 0 0;
      color: #666;
      font-size: 14px;
    }

    .servers-chips {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
    }

    .variables-preview {
      margin: 8px 0 0 0;
      padding: 12px;
      background-color: #1e1e1e;
      color: #d4d4d4;
      font-family: 'Courier New', monospace;
      font-size: 13px;
      border-radius: 4px;
      overflow-x: auto;
    }

    .approval-checkbox {
      margin-top: 16px;
    }

    .step-actions {
      display: flex;
      justify-content: flex-end;
      gap: 12px;
      margin-top: 24px;
      padding-top: 24px;
      border-top: 1px solid #f0f0f0;
    }
  `]
})
export class ExecutionNewComponent implements OnInit {
  playbooks: any[] = [];
  servers: any[] = [];
  selectedPlaybook: any = null;
  selectedServers: any[] = [];
  serverFilter: string = '';
  variablesJson: string = '{}';
  requireApproval: boolean = false;
  executing: boolean = false;

  constructor(
    private apiService: ApiService,
    private router: Router,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.loadPlaybooks();
    this.loadServers();
  }

  loadPlaybooks(): void {
    this.apiService.getPlaybooks().subscribe({
      next: (response) => {
        if (response.success && response.data?.content) {
          this.playbooks = response.data.content.filter((p: any) => p.status === 'PUBLISHED');
        }
      },
      error: (error) => {
        console.error('Error loading playbooks:', error);
        this.snackBar.open('Error loading playbooks', 'Close', { duration: 3000 });
      }
    });
  }

  loadServers(): void {
    this.apiService.getServers().subscribe({
      next: (response) => {
        if (response.success && response.data?.content) {
          this.servers = response.data.content.map((s: any) => ({
            ...s,
            selected: false
          }));
        }
      },
      error: (error) => {
        console.error('Error loading servers:', error);
        this.snackBar.open('Error loading servers', 'Close', { duration: 3000 });
      }
    });
  }

  onPlaybookSelected(): void {
    // Reset server selection when playbook changes
    this.selectedServers = [];
    this.servers.forEach(s => s.selected = false);
  }

  getFilteredServers(): any[] {
    if (!this.serverFilter) {
      return this.servers;
    }
    const filter = this.serverFilter.toLowerCase();
    return this.servers.filter(s =>
      s.hostname.toLowerCase().includes(filter) ||
      s.ipAddress.toLowerCase().includes(filter)
    );
  }

  isServerSelected(server: any): boolean {
    return this.selectedServers.some(s => s.id === server.id);
  }

  onServerToggle(server: any): void {
    if (server.selected) {
      this.selectedServers.push(server);
    } else {
      this.selectedServers = this.selectedServers.filter(s => s.id !== server.id);
    }
  }

  validateVariables(): void {
    try {
      JSON.parse(this.variablesJson);
      this.snackBar.open('Valid JSON', 'Close', { duration: 2000 });
    } catch (e) {
      this.snackBar.open('Invalid JSON: ' + (e as Error).message, 'Close', { duration: 5000 });
    }
  }

  startExecution(): void {
    if (!this.selectedPlaybook || this.selectedServers.length === 0) {
      this.snackBar.open('Please select a playbook and at least one server', 'Close', { duration: 3000 });
      return;
    }

    let variables = {};
    try {
      variables = JSON.parse(this.variablesJson);
    } catch (e) {
      this.snackBar.open('Invalid variables JSON', 'Close', { duration: 3000 });
      return;
    }

    this.executing = true;

    const executionRequest = {
      playbookId: this.selectedPlaybook.id,
      serverIds: this.selectedServers.map(s => s.id),
      variables: variables,
      requireApproval: this.requireApproval
    };

    this.apiService.executePlaybook(executionRequest).subscribe({
      next: (response) => {
        this.executing = false;
        if (response.success && response.data) {
          this.snackBar.open('Execution started successfully!', 'Close', { duration: 3000 });
          this.router.navigate(['/executions', response.data.jobId]);
        }
      },
      error: (error) => {
        this.executing = false;
        this.snackBar.open('Error starting execution: ' + error.error?.message, 'Close', { duration: 5000 });
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/executions']);
  }
}
