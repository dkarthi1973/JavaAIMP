import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatChipsModule } from '@angular/material/chips';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatTabsModule } from '@angular/material/tabs';
import { ApiService } from '../../core/services/api.service';

interface Playbook {
  id?: number;
  name: string;
  description: string;
  content: string;
  playbookType: string;
  status: string;
  aiGenerated: boolean;
  variables?: any;
  metadata?: any;
}

@Component({
  selector: 'app-playbook-detail',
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
    MatChipsModule,
    MatProgressSpinnerModule,
    MatSnackBarModule,
    MatTabsModule
  ],
  template: `
    <div class="playbook-detail-container">
      <div class="header">
        <button mat-icon-button (click)="goBack()">
          <mat-icon>arrow_back</mat-icon>
        </button>
        <div class="header-info">
          <h1>{{ playbook.name || 'New Playbook' }}</h1>
          <mat-chip *ngIf="playbook.aiGenerated" class="ai-chip">
            <mat-icon>auto_awesome</mat-icon>
            AI Generated
          </mat-chip>
          <mat-chip *ngIf="playbook.status" [class]="'status-chip ' + playbook.status.toLowerCase()">
            {{ playbook.status }}
          </mat-chip>
        </div>
        <div class="header-actions">
          <button mat-button (click)="validate()" [disabled]="loading || !playbook.id">
            <mat-icon>check_circle</mat-icon>
            Validate
          </button>
          <button mat-raised-button color="primary" (click)="save()" [disabled]="loading">
            <mat-icon>save</mat-icon>
            Save
          </button>
        </div>
      </div>

      <mat-card *ngIf="loading" class="loading-card">
        <mat-spinner></mat-spinner>
      </mat-card>

      <mat-card *ngIf="!loading" class="content-card">
        <mat-tab-group>
          <!-- Details Tab -->
          <mat-tab label="Details">
            <div class="tab-content">
              <mat-form-field appearance="outline" class="full-width">
                <mat-label>Name</mat-label>
                <input matInput [(ngModel)]="playbook.name" placeholder="Playbook name">
              </mat-form-field>

              <mat-form-field appearance="outline" class="full-width">
                <mat-label>Description</mat-label>
                <textarea
                  matInput
                  [(ngModel)]="playbook.description"
                  placeholder="Describe what this playbook does"
                  rows="3"
                ></textarea>
              </mat-form-field>

              <mat-form-field appearance="outline" class="full-width">
                <mat-label>Type</mat-label>
                <mat-select [(ngModel)]="playbook.playbookType">
                  <mat-option value="ANSIBLE">Ansible</mat-option>
                  <mat-option value="TERRAFORM">Terraform</mat-option>
                  <mat-option value="POWERSHELL">PowerShell</mat-option>
                </mat-select>
              </mat-form-field>
            </div>
          </mat-tab>

          <!-- Content Tab -->
          <mat-tab label="Content">
            <div class="tab-content">
              <div class="editor-toolbar">
                <button mat-button (click)="formatContent()">
                  <mat-icon>format_align_left</mat-icon>
                  Format
                </button>
                <button mat-button (click)="copyContent()">
                  <mat-icon>content_copy</mat-icon>
                  Copy
                </button>
              </div>

              <div class="code-editor">
                <textarea
                  [(ngModel)]="playbook.content"
                  class="code-textarea"
                  placeholder="Enter playbook content here..."
                  spellcheck="false"
                ></textarea>
              </div>

              <div class="editor-info">
                <span>Lines: {{ getLineCount() }}</span>
                <span>Characters: {{ playbook.content ? playbook.content.length : 0 }}</span>
              </div>
            </div>
          </mat-tab>

          <!-- Variables Tab -->
          <mat-tab label="Variables">
            <div class="tab-content">
              <p class="info-text">
                <mat-icon>info</mat-icon>
                Define variables that can be passed during execution
              </p>

              <mat-form-field appearance="outline" class="full-width">
                <mat-label>Variables (JSON)</mat-label>
                <textarea
                  matInput
                  [(ngModel)]="variablesJson"
                  placeholder='{"key": "value"}'
                  rows="10"
                ></textarea>
              </mat-form-field>

              <button mat-button (click)="validateJson()" class="validate-json-btn">
                <mat-icon>check</mat-icon>
                Validate JSON
              </button>
            </div>
          </mat-tab>

          <!-- Metadata Tab -->
          <mat-tab label="Metadata" *ngIf="playbook.id">
            <div class="tab-content">
              <div class="metadata-grid">
                <div class="metadata-item">
                  <label>ID</label>
                  <span>{{ playbook.id }}</span>
                </div>
                <div class="metadata-item">
                  <label>Created At</label>
                  <span>{{ playbook.metadata?.createdAt | date:'medium' }}</span>
                </div>
                <div class="metadata-item">
                  <label>Updated At</label>
                  <span>{{ playbook.metadata?.updatedAt | date:'medium' }}</span>
                </div>
                <div class="metadata-item">
                  <label>Created By</label>
                  <span>{{ playbook.metadata?.createdBy || '-' }}</span>
                </div>
                <div class="metadata-item">
                  <label>Last Modified By</label>
                  <span>{{ playbook.metadata?.lastModifiedBy || '-' }}</span>
                </div>
                <div class="metadata-item">
                  <label>AI Generated</label>
                  <span>{{ playbook.aiGenerated ? 'Yes' : 'No' }}</span>
                </div>
              </div>
            </div>
          </mat-tab>
        </mat-tab-group>
      </mat-card>
    </div>
  `,
  styles: [`
    .playbook-detail-container {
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
      display: flex;
      align-items: center;
      gap: 12px;
    }

    .header h1 {
      font-size: 28px;
      font-weight: 500;
      margin: 0;
      color: #333;
    }

    .ai-chip {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
    }

    .ai-chip mat-icon {
      color: white;
      font-size: 16px;
      width: 16px;
      height: 16px;
    }

    .status-chip {
      font-size: 12px;
    }

    .status-chip.draft { background-color: #ffa726; color: white; }
    .status-chip.validated { background-color: #66bb6a; color: white; }
    .status-chip.published { background-color: #42a5f5; color: white; }

    .header-actions {
      display: flex;
      gap: 8px;
    }

    .header-actions button mat-icon {
      margin-right: 4px;
    }

    .loading-card {
      display: flex;
      justify-content: center;
      align-items: center;
      padding: 48px;
    }

    .content-card {
      min-height: 600px;
    }

    .tab-content {
      padding: 24px;
    }

    .full-width {
      width: 100%;
      margin-bottom: 16px;
    }

    .info-text {
      display: flex;
      align-items: center;
      gap: 8px;
      color: #666;
      margin-bottom: 16px;
      padding: 12px;
      background-color: #e3f2fd;
      border-radius: 4px;
    }

    .info-text mat-icon {
      font-size: 20px;
      width: 20px;
      height: 20px;
    }

    .editor-toolbar {
      display: flex;
      gap: 8px;
      margin-bottom: 16px;
      padding: 8px;
      background-color: #f5f5f5;
      border-radius: 4px;
    }

    .code-editor {
      position: relative;
      border: 1px solid #ddd;
      border-radius: 4px;
      overflow: hidden;
    }

    .code-textarea {
      width: 100%;
      min-height: 500px;
      padding: 16px;
      font-family: 'Courier New', monospace;
      font-size: 14px;
      line-height: 1.6;
      border: none;
      outline: none;
      resize: vertical;
      background-color: #1e1e1e;
      color: #d4d4d4;
    }

    .editor-info {
      display: flex;
      gap: 24px;
      padding: 8px;
      background-color: #f5f5f5;
      border-top: 1px solid #ddd;
      font-size: 12px;
      color: #666;
    }

    .validate-json-btn {
      margin-top: 8px;
    }

    .metadata-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
      gap: 24px;
    }

    .metadata-item {
      display: flex;
      flex-direction: column;
      gap: 8px;
    }

    .metadata-item label {
      font-weight: 600;
      font-size: 14px;
      color: #666;
    }

    .metadata-item span {
      font-size: 16px;
      color: #333;
    }
  `]
})
export class PlaybookDetailComponent implements OnInit {
  playbook: Playbook = {
    name: '',
    description: '',
    content: '',
    playbookType: 'ANSIBLE',
    status: 'DRAFT',
    aiGenerated: false
  };

  variablesJson: string = '{}';
  loading = true;
  playbookId?: number;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private apiService: ApiService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      if (params['id'] && params['id'] !== 'new') {
        this.playbookId = +params['id'];
        this.loadPlaybook();
      } else {
        this.loading = false;
      }
    });
  }

  loadPlaybook(): void {
    if (!this.playbookId) return;

    this.loading = true;
    this.apiService.getPlaybook(this.playbookId).subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.playbook = response.data;
          if (this.playbook.variables) {
            this.variablesJson = JSON.stringify(this.playbook.variables, null, 2);
          }
        }
        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading playbook:', error);
        this.snackBar.open('Error loading playbook', 'Close', { duration: 3000 });
        this.loading = false;
      }
    });
  }

  save(): void {
    // Parse variables JSON
    try {
      this.playbook.variables = JSON.parse(this.variablesJson);
    } catch (e) {
      this.snackBar.open('Invalid variables JSON', 'Close', { duration: 3000 });
      return;
    }

    this.loading = true;
    const request = this.playbook.id
      ? this.apiService.put(`/api/playbooks/${this.playbook.id}`, this.playbook)
      : this.apiService.createPlaybook(this.playbook);

    request.subscribe({
      next: (response) => {
        if (response.success) {
          this.snackBar.open('Playbook saved successfully', 'Close', { duration: 3000 });
          if (!this.playbook.id && response.data?.id) {
            this.router.navigate(['/playbooks', response.data.id]);
          }
        }
        this.loading = false;
      },
      error: (error) => {
        console.error('Error saving playbook:', error);
        this.snackBar.open('Error saving playbook: ' + error.error?.message, 'Close', { duration: 5000 });
        this.loading = false;
      }
    });
  }

  validate(): void {
    if (!this.playbook.id) return;

    this.loading = true;
    this.apiService.validatePlaybook(this.playbook.id).subscribe({
      next: (response) => {
        if (response.success) {
          this.snackBar.open('Playbook validated successfully!', 'Close', { duration: 3000 });
          this.loadPlaybook();
        }
        this.loading = false;
      },
      error: (error) => {
        this.snackBar.open('Validation failed: ' + error.error?.message, 'Close', { duration: 5000 });
        this.loading = false;
      }
    });
  }

  formatContent(): void {
    // Basic YAML/JSON formatting
    try {
      if (this.playbook.playbookType === 'ANSIBLE') {
        // For Ansible, just ensure proper indentation
        const lines = this.playbook.content.split('\n');
        this.playbook.content = lines.map(line => line.trim() ? line : '').join('\n');
      }
      this.snackBar.open('Content formatted', 'Close', { duration: 2000 });
    } catch (e) {
      this.snackBar.open('Error formatting content', 'Close', { duration: 3000 });
    }
  }

  copyContent(): void {
    navigator.clipboard.writeText(this.playbook.content).then(() => {
      this.snackBar.open('Content copied to clipboard', 'Close', { duration: 2000 });
    });
  }

  validateJson(): void {
    try {
      JSON.parse(this.variablesJson);
      this.snackBar.open('Valid JSON', 'Close', { duration: 2000 });
    } catch (e) {
      this.snackBar.open('Invalid JSON: ' + (e as Error).message, 'Close', { duration: 5000 });
    }
  }

  getLineCount(): number {
    return this.playbook.content ? this.playbook.content.split('\n').length : 0;
  }

  goBack(): void {
    this.router.navigate(['/playbooks']);
  }
}
