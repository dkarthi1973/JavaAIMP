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
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatStepperModule } from '@angular/material/stepper';
import { MatChipsModule } from '@angular/material/chips';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { ApiService } from '../../core/services/api.service';

@Component({
  selector: 'app-playbook-generate',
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
    MatProgressSpinnerModule,
    MatStepperModule,
    MatChipsModule,
    MatSnackBarModule
  ],
  template: `
    <div class="generate-container">
      <div class="header">
        <button mat-icon-button (click)="goBack()">
          <mat-icon>arrow_back</mat-icon>
        </button>
        <div>
          <h1>
            <mat-icon class="ai-icon">auto_awesome</mat-icon>
            Generate Playbook with AI
          </h1>
          <p class="subtitle">Describe what you want to automate and let AI create the playbook for you</p>
        </div>
      </div>

      <mat-card class="generate-card">
        <mat-card-content>
          <div class="form-section">
            <h3>What do you want to automate?</h3>
            <mat-form-field appearance="outline" class="full-width">
              <mat-label>Task Description</mat-label>
              <textarea
                matInput
                [(ngModel)]="description"
                placeholder="Example: Install nginx web server, configure SSL, and set up a firewall"
                rows="4"
                [disabled]="generating"
              ></textarea>
              <mat-hint>Be specific about what you want to achieve</mat-hint>
            </mat-form-field>

            <mat-form-field appearance="outline" class="full-width">
              <mat-label>Playbook Type</mat-label>
              <mat-select [(ngModel)]="playbookType" [disabled]="generating">
                <mat-option value="ANSIBLE">Ansible</mat-option>
                <mat-option value="TERRAFORM">Terraform</mat-option>
                <mat-option value="POWERSHELL">PowerShell</mat-option>
              </mat-select>
            </mat-form-field>

            <mat-form-field appearance="outline" class="full-width">
              <mat-label>Target Platform (Optional)</mat-label>
              <mat-select [(ngModel)]="targetPlatform" [disabled]="generating">
                <mat-option value="">Any</mat-option>
                <mat-option value="LINUX">Linux</mat-option>
                <mat-option value="WINDOWS">Windows</mat-option>
              </mat-select>
            </mat-form-field>

            <div class="example-prompts">
              <p><strong>Example Prompts:</strong></p>
              <mat-chip-listbox>
                <mat-chip-option (click)="useExample(0)">
                  Install and configure Apache web server on Ubuntu
                </mat-chip-option>
                <mat-chip-option (click)="useExample(1)">
                  Deploy a Docker container with PostgreSQL database
                </mat-chip-option>
                <mat-chip-option (click)="useExample(2)">
                  Set up monitoring with Prometheus and Grafana
                </mat-chip-option>
                <mat-chip-option (click)="useExample(3)">
                  Configure Windows Server with IIS and SSL certificate
                </mat-chip-option>
              </mat-chip-listbox>
            </div>
          </div>

          <div *ngIf="generating" class="generating-section">
            <mat-spinner diameter="40"></mat-spinner>
            <p>AI is generating your playbook...</p>
            <p class="sub-text">This may take 1-5 minutes depending on complexity</p>
          </div>

          <div *ngIf="generatedPlaybook" class="result-section">
            <h3>
              <mat-icon>check_circle</mat-icon>
              Generated Playbook
            </h3>

            <div class="playbook-preview">
              <div class="preview-header">
                <strong>{{ generatedPlaybook.name }}</strong>
                <button mat-icon-button (click)="copyPlaybook()" matTooltip="Copy">
                  <mat-icon>content_copy</mat-icon>
                </button>
              </div>
              <p class="description">{{ generatedPlaybook.description }}</p>
              <div class="code-preview">
                <pre>{{ generatedPlaybook.content }}</pre>
              </div>
            </div>

            <div class="result-actions">
              <button mat-button (click)="regenerate()">
                <mat-icon>refresh</mat-icon>
                Regenerate
              </button>
              <button mat-raised-button color="primary" (click)="savePlaybook()">
                <mat-icon>save</mat-icon>
                Save Playbook
              </button>
            </div>
          </div>

          <div *ngIf="!generating && !generatedPlaybook" class="action-section">
            <button
              mat-raised-button
              color="accent"
              (click)="generate()"
              [disabled]="!description.trim() || !playbookType"
              class="generate-btn"
            >
              <mat-icon>auto_awesome</mat-icon>
              Generate Playbook
            </button>
          </div>
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: [`
    .generate-container {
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
      display: flex;
      align-items: center;
      gap: 12px;
    }

    .ai-icon {
      font-size: 36px;
      width: 36px;
      height: 36px;
      color: #667eea;
    }

    .subtitle {
      color: #666;
      margin: 0;
      font-size: 16px;
    }

    .generate-card {
      min-height: 400px;
    }

    .form-section {
      margin-bottom: 24px;
    }

    .form-section h3 {
      margin: 0 0 16px 0;
      color: #333;
      font-size: 18px;
      font-weight: 500;
    }

    .full-width {
      width: 100%;
      margin-bottom: 16px;
    }

    .example-prompts {
      margin-top: 24px;
      padding: 16px;
      background-color: #f5f5f5;
      border-radius: 8px;
    }

    .example-prompts p {
      margin: 0 0 12px 0;
      color: #666;
      font-size: 14px;
    }

    .example-prompts mat-chip-listbox {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
    }

    .example-prompts mat-chip-option {
      cursor: pointer;
    }

    .generating-section {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 48px;
      text-align: center;
    }

    .generating-section p {
      margin: 16px 0 0 0;
      font-size: 16px;
      color: #333;
    }

    .generating-section .sub-text {
      font-size: 14px;
      color: #999;
      margin-top: 8px;
    }

    .result-section {
      margin-top: 24px;
    }

    .result-section h3 {
      display: flex;
      align-items: center;
      gap: 8px;
      margin: 0 0 16px 0;
      color: #4caf50;
      font-size: 20px;
    }

    .result-section h3 mat-icon {
      font-size: 24px;
      width: 24px;
      height: 24px;
    }

    .playbook-preview {
      border: 1px solid #ddd;
      border-radius: 8px;
      overflow: hidden;
      margin-bottom: 24px;
    }

    .preview-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 16px;
      background-color: #f5f5f5;
      border-bottom: 1px solid #ddd;
    }

    .preview-header strong {
      font-size: 16px;
      color: #333;
    }

    .description {
      padding: 16px;
      margin: 0;
      color: #666;
      font-size: 14px;
      border-bottom: 1px solid #ddd;
    }

    .code-preview {
      background-color: #1e1e1e;
      padding: 16px;
      max-height: 400px;
      overflow-y: auto;
    }

    .code-preview pre {
      margin: 0;
      color: #d4d4d4;
      font-family: 'Courier New', monospace;
      font-size: 13px;
      line-height: 1.5;
      white-space: pre-wrap;
      word-wrap: break-word;
    }

    .result-actions {
      display: flex;
      justify-content: flex-end;
      gap: 12px;
    }

    .action-section {
      display: flex;
      justify-content: center;
      padding: 24px 0;
    }

    .generate-btn {
      font-size: 16px;
      padding: 0 32px;
      height: 48px;
    }

    .generate-btn mat-icon {
      margin-right: 8px;
    }
  `]
})
export class PlaybookGenerateComponent implements OnInit {
  description: string = '';
  playbookType: string = 'ANSIBLE';
  targetPlatform: string = '';
  generating: boolean = false;
  generatedPlaybook: any = null;

  examples = [
    'Install and configure Apache web server on Ubuntu with SSL enabled',
    'Deploy a Docker container running PostgreSQL database with persistent storage',
    'Set up monitoring infrastructure with Prometheus and Grafana on Linux',
    'Configure Windows Server 2019 with IIS, install SSL certificate, and configure firewall rules'
  ];

  constructor(
    private apiService: ApiService,
    private router: Router,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {}

  useExample(index: number): void {
    this.description = this.examples[index];
    if (index === 3) {
      this.playbookType = 'POWERSHELL';
      this.targetPlatform = 'WINDOWS';
    } else {
      this.playbookType = 'ANSIBLE';
      this.targetPlatform = 'LINUX';
    }
  }

  generate(): void {
    if (!this.description.trim() || !this.playbookType) {
      this.snackBar.open('Please provide a description and select a playbook type', 'Close', { duration: 3000 });
      return;
    }

    this.generating = true;
    this.generatedPlaybook = null;

    const request = {
      description: this.description,
      playbookType: this.playbookType,
      targetPlatform: this.targetPlatform || undefined
    };

    this.apiService.generatePlaybook(request).subscribe({
      next: (response) => {
        this.generating = false;
        if (response.success && response.data) {
          this.generatedPlaybook = response.data;
          this.snackBar.open('Playbook generated successfully!', 'Close', { duration: 3000 });
        } else {
          this.snackBar.open('Failed to generate playbook', 'Close', { duration: 3000 });
        }
      },
      error: (error: any) => {
        this.generating = false;
        console.error('Generation error:', error);

        let errorMessage = 'Error generating playbook';

        // Handle timeout errors specifically
        if (error.name === 'TimeoutError' || error.status === 0) {
          errorMessage = 'Request timed out. The AI generation is taking longer than expected. Please try again or simplify your request.';
        } else if (error.status === 500) {
          errorMessage = 'Server error during playbook generation. Please check the logs and try again.';
        } else if (error.error?.message) {
          errorMessage = 'Error: ' + error.error.message;
        }

        this.snackBar.open(errorMessage, 'Close', { duration: 7000 });
      }
    });
  }

  regenerate(): void {
    this.generatedPlaybook = null;
    this.generate();
  }

  copyPlaybook(): void {
    navigator.clipboard.writeText(this.generatedPlaybook.content).then(() => {
      this.snackBar.open('Playbook copied to clipboard', 'Close', { duration: 2000 });
    });
  }

  savePlaybook(): void {
    if (!this.generatedPlaybook) return;

    this.apiService.createPlaybook(this.generatedPlaybook).subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.snackBar.open('Playbook saved successfully!', 'Close', { duration: 3000 });
          this.router.navigate(['/playbooks', response.data.id]);
        }
      },
      error: (error) => {
        this.snackBar.open('Error saving playbook: ' + error.error?.message, 'Close', { duration: 5000 });
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/playbooks']);
  }
}
