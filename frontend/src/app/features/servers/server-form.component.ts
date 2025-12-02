import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { ApiService } from '../../core/services/api.service';

interface Server {
  id?: number;
  hostname: string;
  ipAddress: string;
  platform: string;
  osVersion: string;
  environment: string;
  sshPort: number;
  sshUsername: string;
  sshPassword?: string;
  sshKeyPath?: string;
  status: string;
  tags: string[];
  description?: string;
}

@Component({
  selector: 'app-server-form',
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
    MatProgressSpinnerModule,
    MatSnackBarModule
  ],
  template: `
    <div class="server-form-container">
      <div class="header">
        <button mat-icon-button (click)="goBack()">
          <mat-icon>arrow_back</mat-icon>
        </button>
        <div>
          <h1>{{ isEditMode ? 'Edit Server' : 'Add New Server' }}</h1>
          <p class="subtitle">{{ isEditMode ? 'Update server configuration' : 'Register a new server for automation' }}</p>
        </div>
      </div>

      <mat-card *ngIf="loading" class="loading-card">
        <mat-spinner></mat-spinner>
      </mat-card>

      <mat-card *ngIf="!loading">
        <mat-card-content>
          <form #serverForm="ngForm" (ngSubmit)="save()">
            <!-- Basic Information -->
            <div class="form-section">
              <h3>Basic Information</h3>

              <mat-form-field appearance="outline" class="full-width">
                <mat-label>Hostname</mat-label>
                <input
                  matInput
                  [(ngModel)]="server.hostname"
                  name="hostname"
                  placeholder="server.example.com"
                  required
                />
                <mat-icon matPrefix>dns</mat-icon>
              </mat-form-field>

              <mat-form-field appearance="outline" class="full-width">
                <mat-label>IP Address</mat-label>
                <input
                  matInput
                  [(ngModel)]="server.ipAddress"
                  name="ipAddress"
                  placeholder="192.168.1.100"
                  required
                />
                <mat-icon matPrefix>lan</mat-icon>
              </mat-form-field>

              <div class="form-row">
                <mat-form-field appearance="outline" class="half-width">
                  <mat-label>Platform</mat-label>
                  <mat-select [(ngModel)]="server.platform" name="platform" required>
                    <mat-option value="LINUX">Linux</mat-option>
                    <mat-option value="WINDOWS">Windows</mat-option>
                    <mat-option value="MAC">Mac</mat-option>
                  </mat-select>
                </mat-form-field>

                <mat-form-field appearance="outline" class="half-width">
                  <mat-label>OS Version</mat-label>
                  <input
                    matInput
                    [(ngModel)]="server.osVersion"
                    name="osVersion"
                    placeholder="Ubuntu 22.04, Windows Server 2019"
                    required
                  />
                </mat-form-field>
              </div>

              <mat-form-field appearance="outline" class="full-width">
                <mat-label>Environment</mat-label>
                <mat-select [(ngModel)]="server.environment" name="environment" required>
                  <mat-option value="DEVELOPMENT">Development</mat-option>
                  <mat-option value="STAGING">Staging</mat-option>
                  <mat-option value="PRODUCTION">Production</mat-option>
                  <mat-option value="TEST">Test</mat-option>
                </mat-select>
              </mat-form-field>

              <mat-form-field appearance="outline" class="full-width">
                <mat-label>Description (Optional)</mat-label>
                <textarea
                  matInput
                  [(ngModel)]="server.description"
                  name="description"
                  placeholder="Describe the purpose of this server"
                  rows="2"
                ></textarea>
              </mat-form-field>
            </div>

            <!-- SSH Configuration -->
            <div class="form-section">
              <h3>SSH Configuration</h3>

              <div class="form-row">
                <mat-form-field appearance="outline" class="half-width">
                  <mat-label>SSH Port</mat-label>
                  <input
                    matInput
                    type="number"
                    [(ngModel)]="server.sshPort"
                    name="sshPort"
                    placeholder="22"
                    required
                  />
                </mat-form-field>

                <mat-form-field appearance="outline" class="half-width">
                  <mat-label>SSH Username</mat-label>
                  <input
                    matInput
                    [(ngModel)]="server.sshUsername"
                    name="sshUsername"
                    placeholder="root, ubuntu, administrator"
                    required
                  />
                  <mat-icon matPrefix>person</mat-icon>
                </mat-form-field>
              </div>

              <div class="auth-method-toggle">
                <button
                  type="button"
                  mat-stroked-button
                  [class.selected]="authMethod === 'password'"
                  (click)="authMethod = 'password'"
                >
                  <mat-icon>vpn_key</mat-icon>
                  Password
                </button>
                <button
                  type="button"
                  mat-stroked-button
                  [class.selected]="authMethod === 'key'"
                  (click)="authMethod = 'key'"
                >
                  <mat-icon>key</mat-icon>
                  SSH Key
                </button>
              </div>

              <mat-form-field *ngIf="authMethod === 'password'" appearance="outline" class="full-width">
                <mat-label>SSH Password</mat-label>
                <input
                  matInput
                  [type]="hidePassword ? 'password' : 'text'"
                  [(ngModel)]="server.sshPassword"
                  name="sshPassword"
                  placeholder="Enter SSH password"
                />
                <mat-icon matPrefix>lock</mat-icon>
                <button
                  mat-icon-button
                  matSuffix
                  type="button"
                  (click)="hidePassword = !hidePassword"
                >
                  <mat-icon>{{ hidePassword ? 'visibility_off' : 'visibility' }}</mat-icon>
                </button>
              </mat-form-field>

              <mat-form-field *ngIf="authMethod === 'key'" appearance="outline" class="full-width">
                <mat-label>SSH Key Path</mat-label>
                <input
                  matInput
                  [(ngModel)]="server.sshKeyPath"
                  name="sshKeyPath"
                  placeholder="/path/to/private/key or paste key content"
                />
                <mat-icon matPrefix>vpn_key</mat-icon>
                <mat-hint>Provide path to SSH private key file</mat-hint>
              </mat-form-field>
            </div>

            <!-- Tags -->
            <div class="form-section">
              <h3>Tags (Optional)</h3>
              <mat-form-field appearance="outline" class="full-width">
                <mat-label>Tags (comma-separated)</mat-label>
                <input
                  matInput
                  [(ngModel)]="tagsInput"
                  name="tags"
                  placeholder="web, database, production"
                />
                <mat-hint>Use tags to organize and filter servers</mat-hint>
              </mat-form-field>
            </div>

            <!-- Actions -->
            <div class="form-actions">
              <button type="button" mat-button (click)="goBack()">
                Cancel
              </button>
              <button
                type="button"
                mat-button
                (click)="testConnection()"
                [disabled]="saving || !server.ipAddress || !server.sshPort"
              >
                <mat-icon>wifi</mat-icon>
                Test Connection
              </button>
              <button
                type="submit"
                mat-raised-button
                color="primary"
                [disabled]="!serverForm.valid || saving"
              >
                <mat-icon>save</mat-icon>
                {{ saving ? 'Saving...' : 'Save Server' }}
              </button>
            </div>
          </form>
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: [`
    .server-form-container {
      padding: 24px;
      max-width: 900px;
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

    .loading-card {
      display: flex;
      justify-content: center;
      align-items: center;
      padding: 48px;
    }

    .form-section {
      margin-bottom: 32px;
    }

    .form-section h3 {
      margin: 0 0 20px 0;
      color: #333;
      font-size: 18px;
      font-weight: 500;
      padding-bottom: 8px;
      border-bottom: 2px solid #1976d2;
    }

    .full-width {
      width: 100%;
      margin-bottom: 16px;
    }

    .form-row {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 16px;
      margin-bottom: 16px;
    }

    .half-width {
      width: 100%;
    }

    .auth-method-toggle {
      display: flex;
      gap: 12px;
      margin-bottom: 20px;
    }

    .auth-method-toggle button {
      flex: 1;
      height: 48px;
      transition: all 0.3s;
    }

    .auth-method-toggle button.selected {
      background-color: #1976d2;
      color: white;
      border-color: #1976d2;
    }

    .auth-method-toggle button mat-icon {
      margin-right: 8px;
    }

    .form-actions {
      display: flex;
      justify-content: flex-end;
      gap: 12px;
      margin-top: 32px;
      padding-top: 24px;
      border-top: 1px solid #f0f0f0;
    }

    .form-actions button mat-icon {
      margin-right: 4px;
    }
  `]
})
export class ServerFormComponent implements OnInit {
  server: Server = {
    hostname: '',
    ipAddress: '',
    platform: 'LINUX',
    osVersion: '',
    environment: 'DEVELOPMENT',
    sshPort: 22,
    sshUsername: '',
    status: 'ACTIVE',
    tags: []
  };

  serverId?: number;
  isEditMode: boolean = false;
  loading: boolean = false;
  saving: boolean = false;
  hidePassword: boolean = true;
  authMethod: string = 'password';
  tagsInput: string = '';

  constructor(
    private apiService: ApiService,
    private router: Router,
    private route: ActivatedRoute,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      if (params['id'] && params['id'] !== 'new') {
        this.serverId = +params['id'];
        this.isEditMode = true;
        this.loadServer();
      }
    });
  }

  loadServer(): void {
    if (!this.serverId) return;

    this.loading = true;
    this.apiService.getServer(this.serverId).subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.server = response.data;
          this.tagsInput = this.server.tags?.join(', ') || '';
          this.authMethod = this.server.sshKeyPath ? 'key' : 'password';
        }
        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading server:', error);
        this.snackBar.open('Error loading server', 'Close', { duration: 3000 });
        this.loading = false;
        this.goBack();
      }
    });
  }

  testConnection(): void {
    const testData = {
      ipAddress: this.server.ipAddress,
      sshPort: this.server.sshPort,
      sshUsername: this.server.sshUsername,
      sshPassword: this.server.sshPassword,
      sshKeyPath: this.server.sshKeyPath
    };

    this.snackBar.open('Testing connection...', '', { duration: 2000 });

    this.apiService.testServerConnection(testData).subscribe({
      next: (response: any) => {
        if (response.success) {
          this.snackBar.open('Connection successful!', 'Close', { duration: 3000 });
        } else {
          this.snackBar.open('Connection failed: ' + response.message, 'Close', { duration: 5000 });
        }
      },
      error: (error: any) => {
        this.snackBar.open('Connection failed: ' + error.error?.message, 'Close', { duration: 5000 });
      }
    });
  }

  save(): void {
    // Parse tags
    this.server.tags = this.tagsInput
      .split(',')
      .map(t => t.trim())
      .filter(t => t.length > 0);

    this.saving = true;

    const request = this.isEditMode && this.serverId
      ? this.apiService.updateServer(this.serverId, this.server)
      : this.apiService.createServer(this.server);

    request.subscribe({
      next: (response) => {
        if (response.success) {
          this.snackBar.open(
            this.isEditMode ? 'Server updated successfully' : 'Server added successfully',
            'Close',
            { duration: 3000 }
          );
          this.router.navigate(['/servers']);
        }
        this.saving = false;
      },
      error: (error) => {
        console.error('Error saving server:', error);
        this.snackBar.open('Error saving server: ' + error.error?.message, 'Close', { duration: 5000 });
        this.saving = false;
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/servers']);
  }
}
