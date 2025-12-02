import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatExpansionModule } from '@angular/material/expansion';
import { MatButtonModule } from '@angular/material/button';
import { MatTabsModule } from '@angular/material/tabs';

@Component({
  selector: 'app-help',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatIconModule,
    MatExpansionModule,
    MatButtonModule,
    MatTabsModule
  ],
  template: `
    <div class="help-container">
      <div class="help-header">
        <mat-icon class="help-icon">help</mat-icon>
        <h1>AIMP User Guide</h1>
        <p class="subtitle">AI-Powered Infrastructure Management Platform</p>
      </div>

      <mat-tab-group>
        <!-- Getting Started Tab -->
        <mat-tab label="Getting Started">
          <mat-card class="content-card">
            <mat-card-header>
              <mat-card-title>Welcome to AIMP</mat-card-title>
            </mat-card-header>
            <mat-card-content>
              <h2><mat-icon>lightbulb</mat-icon> What is AIMP?</h2>
              <p>
                AIMP (AI-Powered Infrastructure Management Platform) is an intelligent automation platform
                that combines traditional infrastructure management with advanced AI capabilities. It helps you:
              </p>
              <ul>
                <li>Automate server management tasks using AI-generated playbooks</li>
                <li>Execute Ansible playbooks and PowerShell scripts across multiple servers</li>
                <li>Monitor execution status in real-time</li>
                <li>Manage workflows with multi-step automation</li>
                <li>Chat with AI to get infrastructure insights and recommendations</li>
              </ul>

              <h2><mat-icon>rocket_launch</mat-icon> Quick Start Guide</h2>
              <div class="steps">
                <div class="step">
                  <div class="step-number">1</div>
                  <div class="step-content">
                    <h3>Login</h3>
                    <p>Use your credentials to access the system:</p>
                    <ul>
                      <li><strong>Default Admin:</strong> username: <code>admin</code>, password: <code>admin123</code></li>
                      <li>Contact your administrator if you don't have credentials</li>
                    </ul>
                  </div>
                </div>

                <div class="step">
                  <div class="step-number">2</div>
                  <div class="step-content">
                    <h3>Explore the Dashboard</h3>
                    <p>After login, you'll see the main dashboard with:</p>
                    <ul>
                      <li>Server statistics (Total, Active, Offline)</li>
                      <li>Playbook statistics</li>
                      <li>Recent execution history</li>
                      <li>Quick action buttons</li>
                    </ul>
                  </div>
                </div>

                <div class="step">
                  <div class="step-number">3</div>
                  <div class="step-content">
                    <h3>Try AI Chat</h3>
                    <p>Navigate to the AI Chat page and ask questions like:</p>
                    <ul>
                      <li>"Generate a playbook to deploy an application"</li>
                      <li>"Show me all running executions"</li>
                      <li>"Help me troubleshoot a failed execution"</li>
                    </ul>
                  </div>
                </div>

                <div class="step">
                  <div class="step-number">4</div>
                  <div class="step-content">
                    <h3>Create Your First Playbook</h3>
                    <p>Go to Playbooks → Generate with AI or Create Manually</p>
                  </div>
                </div>
              </div>
            </mat-card-content>
          </mat-card>
        </mat-tab>

        <!-- Features Tab -->
        <mat-tab label="Features">
          <mat-card class="content-card">
            <mat-card-content>
              <mat-expansion-panel>
                <mat-expansion-panel-header>
                  <mat-panel-title>
                    <mat-icon>dashboard</mat-icon> Dashboard
                  </mat-panel-title>
                </mat-expansion-panel-header>
                <div class="panel-content">
                  <h3>Overview</h3>
                  <p>The dashboard provides a centralized view of your infrastructure:</p>
                  <ul>
                    <li><strong>Statistics Cards:</strong> View counts for servers, playbooks, executions, and success rates</li>
                    <li><strong>Quick Actions:</strong> Buttons to quickly access common tasks</li>
                    <li><strong>Recent Executions:</strong> Table showing latest playbook executions with status</li>
                    <li><strong>Pending Approvals:</strong> Alerts for executions waiting for approval</li>
                  </ul>
                  <p><strong>Auto-Refresh:</strong> The dashboard automatically refreshes every 30 seconds to show latest data.</p>
                </div>
              </mat-expansion-panel>

              <mat-expansion-panel>
                <mat-expansion-panel-header>
                  <mat-panel-title>
                    <mat-icon>chat</mat-icon> AI Chat
                  </mat-panel-title>
                </mat-expansion-panel-header>
                <div class="panel-content">
                  <h3>Conversational AI Assistant</h3>
                  <p>Chat with the AI to get help with infrastructure tasks:</p>

                  <h4>What You Can Ask:</h4>
                  <ul>
                    <li><strong>Playbook Generation:</strong> "Create a playbook to install nginx"</li>
                    <li><strong>Server Status:</strong> "Show me all offline servers"</li>
                    <li><strong>Execution Info:</strong> "What executions are currently running?"</li>
                    <li><strong>Troubleshooting:</strong> "Why did execution job-123 fail?"</li>
                    <li><strong>Best Practices:</strong> "What's the best way to patch multiple servers?"</li>
                  </ul>

                  <h4>Features:</h4>
                  <ul>
                    <li>Multi-turn conversations with context awareness</li>
                    <li>Suggested prompts to get you started</li>
                    <li>Message history saved locally</li>
                    <li>Support for multiple AI agents (Planning, Execution, Validation)</li>
                  </ul>

                  <h4>Tips:</h4>
                  <ul>
                    <li>Be specific in your requests for better results</li>
                    <li>You can ask follow-up questions</li>
                    <li>Use "New Conversation" to start fresh</li>
                  </ul>
                </div>
              </mat-expansion-panel>

              <mat-expansion-panel>
                <mat-expansion-panel-header>
                  <mat-panel-title>
                    <mat-icon>description</mat-icon> Playbooks
                  </mat-panel-title>
                </mat-expansion-panel-header>
                <div class="panel-content">
                  <h3>Automation Playbooks</h3>
                  <p>Playbooks are automation scripts for server management tasks.</p>

                  <h4>Creating Playbooks:</h4>
                  <ul>
                    <li><strong>AI Generation:</strong> Click "Generate with AI" and describe what you want
                      <ul>
                        <li>Example: "Deploy a web application with nginx and SSL"</li>
                        <li>The AI will create an Ansible or PowerShell playbook</li>
                      </ul>
                    </li>
                    <li><strong>Manual Creation:</strong> Click "Create Manually" to write your own
                      <ul>
                        <li>Supports Ansible, Terraform, and PowerShell formats</li>
                        <li>Built-in code editor with syntax support</li>
                      </ul>
                    </li>
                  </ul>

                  <h4>Playbook Actions:</h4>
                  <ul>
                    <li><strong>View:</strong> See playbook details and content</li>
                    <li><strong>Edit:</strong> Modify playbook content</li>
                    <li><strong>Validate:</strong> Use AI to check for syntax errors and security issues</li>
                    <li><strong>Publish:</strong> Make playbook available for execution</li>
                    <li><strong>Clone:</strong> Create a copy to use as a template</li>
                    <li><strong>Delete:</strong> Remove playbook permanently</li>
                  </ul>

                  <h4>Playbook Status:</h4>
                  <ul>
                    <li><span class="status-badge draft">DRAFT</span> - Work in progress, not yet validated</li>
                    <li><span class="status-badge validated">VALIDATED</span> - Passed validation checks</li>
                    <li><span class="status-badge published">PUBLISHED</span> - Ready for execution</li>
                  </ul>

                  <h4>Variables:</h4>
                  <p>Define variables in JSON format to make playbooks reusable:</p>
                  <pre>{{"{"}}
  "server_name": "web-server-01",
  "port": 8080,
  "ssl_enabled": true
{{"}"}}</pre>
                </div>
              </mat-expansion-panel>

              <mat-expansion-panel>
                <mat-expansion-panel-header>
                  <mat-panel-title>
                    <mat-icon>play_circle</mat-icon> Executions
                  </mat-panel-title>
                </mat-expansion-panel-header>
                <div class="panel-content">
                  <h3>Playbook Execution</h3>
                  <p>Execute playbooks on target servers and monitor progress.</p>

                  <h4>Starting an Execution:</h4>
                  <ol>
                    <li>Navigate to Executions → New Execution</li>
                    <li>Select a published playbook</li>
                    <li>Choose target servers</li>
                    <li>Provide variable values if needed</li>
                    <li>Click Execute</li>
                  </ol>

                  <h4>Execution Status:</h4>
                  <ul>
                    <li><span class="status-badge pending">PENDING</span> - Waiting for approval</li>
                    <li><span class="status-badge running">RUNNING</span> - Currently executing</li>
                    <li><span class="status-badge completed">COMPLETED</span> - Finished successfully</li>
                    <li><span class="status-badge failed">FAILED</span> - Execution failed</li>
                    <li><span class="status-badge cancelled">CANCELLED</span> - Manually stopped</li>
                  </ul>

                  <h4>Real-time Monitoring:</h4>
                  <ul>
                    <li>Live progress updates via WebSocket</li>
                    <li>Streaming logs as execution proceeds</li>
                    <li>Progress bar for running executions</li>
                    <li>Auto-refresh every 10 seconds</li>
                  </ul>

                  <h4>Execution Actions:</h4>
                  <ul>
                    <li><strong>View Details:</strong> See full execution logs and results</li>
                    <li><strong>Cancel:</strong> Stop a running execution</li>
                    <li><strong>Retry:</strong> Re-run a failed execution</li>
                    <li><strong>Approve/Reject:</strong> For executions requiring approval</li>
                  </ul>

                  <h4>Approval Workflow:</h4>
                  <p>Production executions require approval:</p>
                  <ol>
                    <li>Operator submits execution request</li>
                    <li>Status shows as PENDING_APPROVAL</li>
                    <li>Admin approves or rejects</li>
                    <li>Approved executions start automatically</li>
                  </ol>
                </div>
              </mat-expansion-panel>

              <mat-expansion-panel>
                <mat-expansion-panel-header>
                  <mat-panel-title>
                    <mat-icon>dns</mat-icon> Servers
                  </mat-panel-title>
                </mat-expansion-panel-header>
                <div class="panel-content">
                  <h3>Server Management</h3>
                  <p>Manage your infrastructure server inventory.</p>

                  <h4>Server Information:</h4>
                  <ul>
                    <li><strong>Hostname:</strong> Server name</li>
                    <li><strong>IP Address:</strong> Network address</li>
                    <li><strong>Platform:</strong> Linux or Windows</li>
                    <li><strong>Environment:</strong> DEV, QA, UAT, or PROD</li>
                    <li><strong>Status:</strong> Active, Inactive, or Offline</li>
                  </ul>

                  <h4>Server Actions:</h4>
                  <ul>
                    <li><strong>Add Server:</strong> Register new servers</li>
                    <li><strong>Health Check:</strong> Verify server connectivity</li>
                    <li><strong>Edit:</strong> Update server details</li>
                    <li><strong>Delete:</strong> Remove from inventory</li>
                  </ul>

                  <h4>Server Statistics:</h4>
                  <p>View counts by:</p>
                  <ul>
                    <li>Platform (Linux/Windows)</li>
                    <li>Status (Active/Offline)</li>
                    <li>Environment</li>
                  </ul>
                </div>
              </mat-expansion-panel>

              <mat-expansion-panel>
                <mat-expansion-panel-header>
                  <mat-panel-title>
                    <mat-icon>account_tree</mat-icon> Workflows
                  </mat-panel-title>
                </mat-expansion-panel-header>
                <div class="panel-content">
                  <h3>Multi-Step Workflows</h3>
                  <p>Create complex automation with multiple steps.</p>

                  <h4>What are Workflows?</h4>
                  <p>Workflows allow you to chain multiple playbooks together:</p>
                  <ul>
                    <li>Execute playbooks in sequence</li>
                    <li>Define dependencies between steps</li>
                    <li>Handle conditional execution</li>
                    <li>Coordinate across multiple servers</li>
                  </ul>

                  <h4>Example Workflow:</h4>
                  <ol>
                    <li>Step 1: Backup database</li>
                    <li>Step 2: Deploy new application version</li>
                    <li>Step 3: Run database migrations</li>
                    <li>Step 4: Restart application servers</li>
                    <li>Step 5: Run smoke tests</li>
                  </ol>

                  <h4>Creating Workflows:</h4>
                  <ol>
                    <li>Click "Create Workflow"</li>
                    <li>Add workflow name and description</li>
                    <li>Add steps by selecting playbooks</li>
                    <li>Configure step order and dependencies</li>
                    <li>Save and execute</li>
                  </ol>
                </div>
              </mat-expansion-panel>
            </mat-card-content>
          </mat-card>
        </mat-tab>

        <!-- User Roles Tab -->
        <mat-tab label="User Roles">
          <mat-card class="content-card">
            <mat-card-content>
              <h2><mat-icon>security</mat-icon> Role-Based Access Control</h2>
              <p>AIMP uses four user roles with different permissions:</p>

              <div class="role-card">
                <h3><mat-icon>admin_panel_settings</mat-icon> Administrator (ADMIN)</h3>
                <p><strong>Full System Access</strong></p>
                <ul>
                  <li>All permissions (wildcard *)</li>
                  <li>User management</li>
                  <li>System configuration</li>
                  <li>Approve/reject executions</li>
                  <li>Access all features</li>
                </ul>
              </div>

              <div class="role-card">
                <h3><mat-icon>engineering</mat-icon> Developer (DEVELOPER)</h3>
                <p><strong>Playbook & Workflow Development</strong></p>
                <ul>
                  <li>Create and edit playbooks</li>
                  <li>Create workflows</li>
                  <li>View servers and executions</li>
                  <li>Cannot execute on production servers</li>
                </ul>
              </div>

              <div class="role-card">
                <h3><mat-icon>settings</mat-icon> Operator (OPERATOR)</h3>
                <p><strong>Execution Management</strong></p>
                <ul>
                  <li>Execute playbooks</li>
                  <li>View playbooks (read-only)</li>
                  <li>Monitor executions</li>
                  <li>Cannot create or modify playbooks</li>
                </ul>
              </div>

              <div class="role-card">
                <h3><mat-icon>visibility</mat-icon> Viewer (VIEWER)</h3>
                <p><strong>Read-Only Access</strong></p>
                <ul>
                  <li>View playbooks</li>
                  <li>View servers</li>
                  <li>View executions</li>
                  <li>View workflows</li>
                  <li>No create, edit, or execute permissions</li>
                </ul>
              </div>
            </mat-card-content>
          </mat-card>
        </mat-tab>

        <!-- FAQ Tab -->
        <mat-tab label="FAQ">
          <mat-card class="content-card">
            <mat-card-content>
              <h2><mat-icon>question_answer</mat-icon> Frequently Asked Questions</h2>

              <mat-expansion-panel>
                <mat-expansion-panel-header>
                  <mat-panel-title>How do I change my password?</mat-panel-title>
                </mat-expansion-panel-header>
                <div class="panel-content">
                  <p>Currently, password changes must be done by an administrator. Contact your system admin to request a password change.</p>
                </div>
              </mat-expansion-panel>

              <mat-expansion-panel>
                <mat-expansion-panel-header>
                  <mat-panel-title>What playbook formats are supported?</mat-panel-title>
                </mat-expansion-panel-header>
                <div class="panel-content">
                  <p>AIMP supports three playbook formats:</p>
                  <ul>
                    <li><strong>Ansible:</strong> For Linux servers (YAML format)</li>
                    <li><strong>PowerShell:</strong> For Windows servers (.ps1 scripts)</li>
                    <li><strong>Terraform:</strong> For infrastructure provisioning (planned)</li>
                  </ul>
                </div>
              </mat-expansion-panel>

              <mat-expansion-panel>
                <mat-expansion-panel-header>
                  <mat-panel-title>How accurate is the AI-generated playbooks?</mat-panel-title>
                </mat-expansion-panel-header>
                <div class="panel-content">
                  <p>AI-generated playbooks are created using advanced LLM models (Llama 3.1, Mistral, DeepSeek) and validated automatically. However:</p>
                  <ul>
                    <li>Always review AI-generated playbooks before execution</li>
                    <li>Use the "Validate" feature to check for errors</li>
                    <li>Test on non-production servers first</li>
                    <li>The AI learns from existing playbooks in the system</li>
                  </ul>
                </div>
              </mat-expansion-panel>

              <mat-expansion-panel>
                <mat-expansion-panel-header>
                  <mat-panel-title>Can I execute on multiple servers at once?</mat-panel-title>
                </mat-expansion-panel-header>
                <div class="panel-content">
                  <p>Yes! When creating an execution, you can select multiple target servers. The playbook will be executed in parallel across all selected servers.</p>
                  <p><strong>Tip:</strong> Use server groups or tags to easily select multiple servers.</p>
                </div>
              </mat-expansion-panel>

              <mat-expansion-panel>
                <mat-expansion-panel-header>
                  <mat-panel-title>What happens if an execution fails?</mat-panel-title>
                </mat-expansion-panel-header>
                <div class="panel-content">
                  <p>When an execution fails:</p>
                  <ul>
                    <li>The status changes to FAILED</li>
                    <li>Error logs are captured and displayed</li>
                    <li>You can view detailed error messages</li>
                    <li>Use the "Retry" button to re-run after fixing issues</li>
                    <li>Ask the AI Chat for troubleshooting help</li>
                  </ul>
                </div>
              </mat-expansion-panel>

              <mat-expansion-panel>
                <mat-expansion-panel-header>
                  <mat-panel-title>How do I get execution notifications?</mat-panel-title>
                </mat-expansion-panel-header>
                <div class="panel-content">
                  <p>Real-time notifications are displayed in the UI via WebSocket connections. For email notifications, contact your administrator to configure SMTP settings.</p>
                </div>
              </mat-expansion-panel>

              <mat-expansion-panel>
                <mat-expansion-panel-header>
                  <mat-panel-title>Can I schedule executions?</mat-panel-title>
                </mat-expansion-panel-header>
                <div class="panel-content">
                  <p>Scheduled executions are planned for a future release. Currently, you can create workflows with manual triggers.</p>
                </div>
              </mat-expansion-panel>

              <mat-expansion-panel>
                <mat-expansion-panel-header>
                  <mat-panel-title>Where are the execution logs stored?</mat-panel-title>
                </mat-expansion-panel-header>
                <div class="panel-content">
                  <p>Execution logs are stored in the database and available through the Executions page. Click on any execution to view detailed logs. Logs are retained based on your organization's retention policy.</p>
                </div>
              </mat-expansion-panel>

              <mat-expansion-panel>
                <mat-expansion-panel-header>
                  <mat-panel-title>How do I report bugs or request features?</mat-panel-title>
                </mat-expansion-panel-header>
                <div class="panel-content">
                  <p>Contact your system administrator or project team to report bugs or request new features. Provide details about:</p>
                  <ul>
                    <li>What you were trying to do</li>
                    <li>What happened vs. what you expected</li>
                    <li>Any error messages you saw</li>
                    <li>Steps to reproduce the issue</li>
                  </ul>
                </div>
              </mat-expansion-panel>
            </mat-card-content>
          </mat-card>
        </mat-tab>

        <!-- Best Practices Tab -->
        <mat-tab label="Best Practices">
          <mat-card class="content-card">
            <mat-card-content>
              <h2><mat-icon>workspace_premium</mat-icon> Best Practices</h2>

              <h3><mat-icon>security</mat-icon> Security</h3>
              <ul>
                <li>Change default passwords immediately after first login</li>
                <li>Use strong passwords (minimum 12 characters, mix of letters, numbers, symbols)</li>
                <li>Never share credentials</li>
                <li>Review AI-generated playbooks for security issues before execution</li>
                <li>Use approval workflow for production executions</li>
                <li>Limit access based on principle of least privilege</li>
              </ul>

              <h3><mat-icon>code</mat-icon> Playbook Development</h3>
              <ul>
                <li>Use descriptive names for playbooks (e.g., "Deploy-WebApp-Nginx" not "playbook1")</li>
                <li>Add detailed descriptions explaining what the playbook does</li>
                <li>Use variables instead of hardcoded values</li>
                <li>Test playbooks on development servers first</li>
                <li>Always validate playbooks before publishing</li>
                <li>Version your playbooks by cloning and modifying</li>
                <li>Document prerequisites and dependencies</li>
              </ul>

              <h3><mat-icon>play_circle</mat-icon> Execution</h3>
              <ul>
                <li>Review execution plan before starting</li>
                <li>Double-check target servers (especially for production)</li>
                <li>Monitor executions in real-time</li>
                <li>Keep execution logs for audit purposes</li>
                <li>Use workflows for complex multi-step operations</li>
                <li>Schedule maintenance windows for production changes</li>
                <li>Have rollback plans ready</li>
              </ul>

              <h3><mat-icon>speed</mat-icon> Performance</h3>
              <ul>
                <li>Limit concurrent executions to avoid overload</li>
                <li>Break large server groups into smaller batches</li>
                <li>Use workflows for sequential operations</li>
                <li>Clean up old executions and logs periodically</li>
                <li>Archive unused playbooks</li>
              </ul>

              <h3><mat-icon>group</mat-icon> Collaboration</h3>
              <ul>
                <li>Use clear naming conventions</li>
                <li>Document your playbooks thoroughly</li>
                <li>Share successful playbooks with your team</li>
                <li>Use the AI Chat to learn from others' questions</li>
                <li>Maintain a knowledge base of common tasks</li>
              </ul>
            </mat-card-content>
          </mat-card>
        </mat-tab>

        <!-- Troubleshooting Tab -->
        <mat-tab label="Troubleshooting">
          <mat-card class="content-card">
            <mat-card-content>
              <h2><mat-icon>build</mat-icon> Troubleshooting Guide</h2>

              <h3>Common Issues and Solutions</h3>

              <mat-expansion-panel>
                <mat-expansion-panel-header>
                  <mat-panel-title>Cannot login / Authentication failed</mat-panel-title>
                </mat-expansion-panel-header>
                <div class="panel-content">
                  <p><strong>Solutions:</strong></p>
                  <ul>
                    <li>Verify username and password are correct (case-sensitive)</li>
                    <li>Clear browser cache and cookies</li>
                    <li>Try a different browser</li>
                    <li>Contact administrator to reset password</li>
                    <li>Check if your account is locked or disabled</li>
                  </ul>
                </div>
              </mat-expansion-panel>

              <mat-expansion-panel>
                <mat-expansion-panel-header>
                  <mat-panel-title>Playbook execution fails immediately</mat-panel-title>
                </mat-expansion-panel-header>
                <div class="panel-content">
                  <p><strong>Possible Causes:</strong></p>
                  <ul>
                    <li>Target server is offline or unreachable</li>
                    <li>Invalid playbook syntax</li>
                    <li>Missing required variables</li>
                    <li>Permission issues on target server</li>
                  </ul>
                  <p><strong>Solutions:</strong></p>
                  <ul>
                    <li>Check server health status</li>
                    <li>Validate playbook before execution</li>
                    <li>Verify all required variables are provided</li>
                    <li>Check execution logs for specific error messages</li>
                    <li>Ask AI Chat: "Why did execution [job-id] fail?"</li>
                  </ul>
                </div>
              </mat-expansion-panel>

              <mat-expansion-panel>
                <mat-expansion-panel-header>
                  <mat-panel-title>Real-time updates not working</mat-panel-title>
                </mat-expansion-panel-header>
                <div class="panel-content">
                  <p><strong>Solutions:</strong></p>
                  <ul>
                    <li>Refresh the page (F5)</li>
                    <li>Check internet connection</li>
                    <li>Verify WebSocket connection in browser console</li>
                    <li>Contact administrator if problem persists</li>
                  </ul>
                </div>
              </mat-expansion-panel>

              <mat-expansion-panel>
                <mat-expansion-panel-header>
                  <mat-panel-title>AI-generated playbook doesn't work</mat-panel-title>
                </mat-expansion-panel-header>
                <div class="panel-content">
                  <p><strong>Solutions:</strong></p>
                  <ul>
                    <li>Click "Validate" to check for errors</li>
                    <li>Review the playbook content manually</li>
                    <li>Try regenerating with more specific description</li>
                    <li>Ask AI Chat to help fix the playbook</li>
                    <li>Test on a development server first</li>
                  </ul>
                </div>
              </mat-expansion-panel>

              <mat-expansion-panel>
                <mat-expansion-panel-header>
                  <mat-panel-title>Page loading slowly</mat-panel-title>
                </mat-expansion-panel-header>
                <div class="panel-content">
                  <p><strong>Solutions:</strong></p>
                  <ul>
                    <li>Check your internet connection</li>
                    <li>Clear browser cache</li>
                    <li>Close unnecessary browser tabs</li>
                    <li>Try a different browser</li>
                    <li>Contact administrator if server is slow</li>
                  </ul>
                </div>
              </mat-expansion-panel>

              <h3><mat-icon>contact_support</mat-icon> Getting Help</h3>
              <p>If you can't resolve your issue:</p>
              <ol>
                <li>Try the AI Chat with your specific question</li>
                <li>Check this help documentation</li>
                <li>Note any error messages</li>
                <li>Contact your system administrator with:
                  <ul>
                    <li>What you were trying to do</li>
                    <li>What happened (include error messages)</li>
                    <li>Steps to reproduce</li>
                    <li>Browser and version you're using</li>
                  </ul>
                </li>
              </ol>
            </mat-card-content>
          </mat-card>
        </mat-tab>

        <!-- End-to-End Tutorial Tab -->
        <mat-tab label="End-to-End Tutorial">
          <mat-card class="content-card">
            <mat-card-header>
              <mat-card-title>
                <mat-icon>school</mat-icon>
                Complete Workflow Tutorial
              </mat-card-title>
            </mat-card-header>
            <mat-card-content>
              <p class="intro">
                This tutorial walks you through a complete automation workflow in AIMP, from adding servers
                to executing playbooks. Follow these steps to experience the full power of the platform.
              </p>

              <div class="tutorial-steps">
                <!-- Step 1: Add Servers -->
                <div class="tutorial-step">
                  <div class="step-header">
                    <div class="step-badge">Step 1</div>
                    <h2><mat-icon>dns</mat-icon> Add Your Servers</h2>
                  </div>
                  <div class="step-body">
                    <p><strong>Objective:</strong> Register servers that will be managed by AIMP</p>

                    <h4>Actions:</h4>
                    <ol>
                      <li>Navigate to <strong>Servers</strong> from the left navigation menu</li>
                      <li>Click <strong>"Add Server"</strong> button</li>
                      <li>Fill in the server details:
                        <ul class="sub-list">
                          <li><strong>Hostname:</strong> e.g., web-server-01.example.com</li>
                          <li><strong>IP Address:</strong> e.g., 192.168.1.100</li>
                          <li><strong>Platform:</strong> Linux or Windows</li>
                          <li><strong>OS Version:</strong> e.g., Ubuntu 22.04</li>
                          <li><strong>Environment:</strong> Development, Staging, or Production</li>
                        </ul>
                      </li>
                      <li>Configure SSH access:
                        <ul class="sub-list">
                          <li><strong>SSH Port:</strong> 22 (default)</li>
                          <li><strong>SSH Username:</strong> ubuntu, root, or administrator</li>
                          <li><strong>Authentication:</strong> Choose Password or SSH Key</li>
                        </ul>
                      </li>
                      <li>Click <strong>"Test Connection"</strong> to verify connectivity</li>
                      <li>Click <strong>"Save Server"</strong></li>
                    </ol>

                    <div class="tip-box">
                      <mat-icon>tips_and_updates</mat-icon>
                      <div>
                        <strong>Tip:</strong> Add multiple servers to test batch execution capabilities.
                        Use tags like "web", "database", "production" to organize servers.
                      </div>
                    </div>
                  </div>
                </div>

                <!-- Step 2: Create/Generate Playbook -->
                <div class="tutorial-step">
                  <div class="step-header">
                    <div class="step-badge">Step 2</div>
                    <h2><mat-icon>auto_awesome</mat-icon> Create a Playbook</h2>
                  </div>
                  <div class="step-body">
                    <p><strong>Objective:</strong> Create an automation playbook (manually or with AI)</p>

                    <h4>Option A: Generate with AI (Recommended for Beginners)</h4>
                    <ol>
                      <li>Navigate to <strong>Playbooks</strong> page</li>
                      <li>Click <strong>"Generate with AI"</strong></li>
                      <li>Describe what you want to automate, e.g.:
                        <div class="code-example">
                          "Install and configure nginx web server with SSL enabled on Ubuntu"
                        </div>
                      </li>
                      <li>Select <strong>Playbook Type</strong>: Ansible (for Linux) or PowerShell (for Windows)</li>
                      <li>Select <strong>Target Platform</strong>: Linux or Windows</li>
                      <li>Click <strong>"Generate Playbook"</strong></li>
                      <li>Wait 30-60 seconds for AI to create the playbook</li>
                      <li>Review the generated content</li>
                      <li>Click <strong>"Save Playbook"</strong></li>
                    </ol>

                    <h4>Option B: Create Manually</h4>
                    <ol>
                      <li>Click <strong>"Create Manually"</strong></li>
                      <li>Fill in playbook details:
                        <ul class="sub-list">
                          <li><strong>Name:</strong> e.g., "Install Nginx"</li>
                          <li><strong>Description:</strong> Brief description</li>
                          <li><strong>Type:</strong> Ansible, Terraform, or PowerShell</li>
                        </ul>
                      </li>
                      <li>Go to <strong>Content</strong> tab</li>
                      <li>Write your playbook code</li>
                      <li>Click <strong>"Validate"</strong> to check syntax</li>
                      <li>Click <strong>"Save"</strong></li>
                    </ol>

                    <div class="example-box">
                      <strong>Example AI Prompts:</strong>
                      <ul>
                        <li>"Deploy Docker container running PostgreSQL database"</li>
                        <li>"Configure Windows Server with IIS and SSL certificate"</li>
                        <li>"Set up monitoring with Prometheus on Linux"</li>
                        <li>"Install and configure Apache web server"</li>
                      </ul>
                    </div>
                  </div>
                </div>

                <!-- Step 3: Publish Playbook -->
                <div class="tutorial-step">
                  <div class="step-header">
                    <div class="step-badge">Step 3</div>
                    <h2><mat-icon>publish</mat-icon> Validate & Publish</h2>
                  </div>
                  <div class="step-body">
                    <p><strong>Objective:</strong> Validate and publish the playbook for execution</p>

                    <ol>
                      <li>Go to <strong>Playbooks</strong> list</li>
                      <li>Find your playbook (it will have status "DRAFT")</li>
                      <li>Click the <strong>⋮</strong> menu button</li>
                      <li>Select <strong>"Validate"</strong>
                        <ul class="sub-list">
                          <li>System will check syntax and structure</li>
                          <li>Review any validation errors</li>
                          <li>Fix errors if needed by editing the playbook</li>
                        </ul>
                      </li>
                      <li>Once validated successfully, click <strong>⋮</strong> menu again</li>
                      <li>Select <strong>"Publish"</strong>
                        <ul class="sub-list">
                          <li>Status changes to "PUBLISHED"</li>
                          <li>Playbook is now ready for execution</li>
                        </ul>
                      </li>
                    </ol>

                    <div class="warning-box">
                      <mat-icon>warning</mat-icon>
                      <div>
                        <strong>Important:</strong> Only PUBLISHED playbooks can be executed.
                        DRAFT playbooks are for editing only.
                      </div>
                    </div>
                  </div>
                </div>

                <!-- Step 4: Execute Playbook -->
                <div class="tutorial-step">
                  <div class="step-header">
                    <div class="step-badge">Step 4</div>
                    <h2><mat-icon>play_circle</mat-icon> Execute the Playbook</h2>
                  </div>
                  <div class="step-body">
                    <p><strong>Objective:</strong> Run the playbook on your target servers</p>

                    <ol>
                      <li>Navigate to <strong>Executions</strong> page</li>
                      <li>Click <strong>"New Execution"</strong></li>
                      <li><strong>Step 1 - Select Playbook:</strong>
                        <ul class="sub-list">
                          <li>Choose your published playbook from the dropdown</li>
                          <li>Review playbook details</li>
                          <li>Click <strong>"Next"</strong></li>
                        </ul>
                      </li>
                      <li><strong>Step 2 - Select Servers:</strong>
                        <ul class="sub-list">
                          <li>Use the filter to find your servers</li>
                          <li>Check the boxes next to target servers</li>
                          <li>You can select multiple servers for batch execution</li>
                          <li>Click <strong>"Next"</strong></li>
                        </ul>
                      </li>
                      <li><strong>Step 3 - Configure Variables (Optional):</strong>
                        <ul class="sub-list">
                          <li>Provide execution variables in JSON format, e.g.:</li>
                        </ul>
                        <div class="code-example">{{ '{' }}
  "server_name": "production-web",
  "app_version": "2.1.0",
  "enable_ssl": true
{{ '}' }}</div>
                        <ul class="sub-list">
                          <li>Click <strong>"Validate JSON"</strong> to check syntax</li>
                          <li>Click <strong>"Next"</strong></li>
                        </ul>
                      </li>
                      <li><strong>Step 4 - Review & Execute:</strong>
                        <ul class="sub-list">
                          <li>Review all configuration</li>
                          <li>Optionally check "Require approval before execution"</li>
                          <li>Click <strong>"Start Execution"</strong></li>
                        </ul>
                      </li>
                    </ol>
                  </div>
                </div>

                <!-- Step 5: Monitor Execution -->
                <div class="tutorial-step">
                  <div class="step-header">
                    <div class="step-badge">Step 5</div>
                    <h2><mat-icon>visibility</mat-icon> Monitor Progress</h2>
                  </div>
                  <div class="step-body">
                    <p><strong>Objective:</strong> Track execution progress and view results</p>

                    <ol>
                      <li>You'll be redirected to the <strong>Execution Detail</strong> page automatically</li>
                      <li>Monitor the status banner showing:
                        <ul class="sub-list">
                          <li>Current status (RUNNING, COMPLETED, FAILED)</li>
                          <li>Progress percentage</li>
                        </ul>
                      </li>
                      <li>Review execution information:
                        <ul class="sub-list">
                          <li>Playbook name</li>
                          <li>Target servers</li>
                          <li>Start time and duration</li>
                        </ul>
                      </li>
                      <li>Switch to <strong>Logs</strong> tab to see real-time output</li>
                      <li>Once completed, check the <strong>Results</strong> tab for:
                        <ul class="sub-list">
                          <li>Execution output</li>
                          <li>Success/failure status</li>
                          <li>Any error messages</li>
                        </ul>
                      </li>
                    </ol>

                    <div class="success-box">
                      <mat-icon>check_circle</mat-icon>
                      <div>
                        <strong>Success!</strong> You've completed your first end-to-end automation workflow.
                        Your playbook has been executed on your servers.
                      </div>
                    </div>
                  </div>
                </div>

                <!-- Step 6: Next Steps -->
                <div class="tutorial-step">
                  <div class="step-header">
                    <div class="step-badge">Step 6</div>
                    <h2><mat-icon>trending_up</mat-icon> What's Next?</h2>
                  </div>
                  <div class="step-body">
                    <p><strong>Continue exploring AIMP capabilities:</strong></p>

                    <div class="next-actions">
                      <div class="action-card">
                        <mat-icon>chat</mat-icon>
                        <h4>Try AI Chat</h4>
                        <p>Ask questions about your infrastructure and get AI-powered insights</p>
                      </div>

                      <div class="action-card">
                        <mat-icon>account_tree</mat-icon>
                        <h4>Create Workflows</h4>
                        <p>Combine multiple playbooks into automated workflows</p>
                      </div>

                      <div class="action-card">
                        <mat-icon>content_copy</mat-icon>
                        <h4>Clone Playbooks</h4>
                        <p>Duplicate existing playbooks and customize for different environments</p>
                      </div>

                      <div class="action-card">
                        <mat-icon>schedule</mat-icon>
                        <h4>Schedule Executions</h4>
                        <p>Set up recurring executions for maintenance tasks</p>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <div class="tutorial-footer">
                <h3><mat-icon>help</mat-icon> Need Help?</h3>
                <p>
                  If you encounter any issues during this tutorial, check the
                  <strong>Troubleshooting</strong> tab or use the <strong>AI Chat</strong>
                  to ask specific questions about your setup.
                </p>
              </div>
            </mat-card-content>
          </mat-card>
        </mat-tab>
      </mat-tab-group>
    </div>
  `,
  styles: [`
    .help-container {
      padding: 24px;
      max-width: 1200px;
      margin: 0 auto;
    }

    .help-header {
      text-align: center;
      margin-bottom: 32px;
    }

    .help-icon {
      font-size: 64px;
      width: 64px;
      height: 64px;
      color: #667eea;
      margin-bottom: 16px;
    }

    .help-header h1 {
      font-size: 36px;
      font-weight: 500;
      margin: 0 0 8px 0;
      color: #333;
    }

    .subtitle {
      color: #666;
      font-size: 18px;
      margin: 0;
    }

    .content-card {
      margin-top: 24px;
    }

    .content-card h2 {
      display: flex;
      align-items: center;
      gap: 12px;
      color: #333;
      margin-bottom: 16px;
    }

    .content-card h2 mat-icon {
      color: #667eea;
    }

    .content-card h3 {
      display: flex;
      align-items: center;
      gap: 8px;
      color: #555;
      margin-top: 24px;
    }

    .content-card h4 {
      color: #666;
      margin-top: 16px;
    }

    .content-card ul, .content-card ol {
      line-height: 1.8;
    }

    .content-card li {
      margin-bottom: 8px;
    }

    .content-card code {
      background-color: #f5f5f5;
      padding: 2px 6px;
      border-radius: 3px;
      font-family: monospace;
      color: #d63384;
    }

    .content-card pre {
      background-color: #1e1e1e;
      color: #d4d4d4;
      padding: 16px;
      border-radius: 4px;
      overflow-x: auto;
    }

    .steps {
      margin-top: 24px;
    }

    .step {
      display: flex;
      gap: 20px;
      margin-bottom: 32px;
    }

    .step-number {
      flex-shrink: 0;
      width: 48px;
      height: 48px;
      border-radius: 50%;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 24px;
      font-weight: bold;
    }

    .step-content {
      flex: 1;
    }

    .step-content h3 {
      margin-top: 0;
      color: #333;
    }

    .panel-content {
      padding: 16px;
    }

    .role-card {
      border: 1px solid #e0e0e0;
      border-radius: 8px;
      padding: 20px;
      margin-bottom: 16px;
      background-color: #f9f9f9;
    }

    .role-card h3 {
      display: flex;
      align-items: center;
      gap: 12px;
      color: #333;
      margin-top: 0;
    }

    .role-card mat-icon {
      color: #667eea;
    }

    .status-badge {
      display: inline-block;
      padding: 4px 12px;
      border-radius: 12px;
      font-size: 12px;
      font-weight: 500;
      margin: 0 4px;
    }

    .status-badge.draft {
      background-color: #ffa726;
      color: white;
    }

    .status-badge.validated {
      background-color: #66bb6a;
      color: white;
    }

    .status-badge.published {
      background-color: #42a5f5;
      color: white;
    }

    .status-badge.pending {
      background-color: #ff9800;
      color: white;
    }

    .status-badge.running {
      background-color: #2196f3;
      color: white;
    }

    .status-badge.completed {
      background-color: #4caf50;
      color: white;
    }

    .status-badge.failed {
      background-color: #f44336;
      color: white;
    }

    .status-badge.cancelled {
      background-color: #9e9e9e;
      color: white;
    }

    mat-expansion-panel {
      margin-bottom: 16px;
    }

    mat-panel-title {
      display: flex;
      align-items: center;
      gap: 12px;
    }

    mat-panel-title mat-icon {
      color: #667eea;
    }

    /* End-to-End Tutorial Styles */
    .intro {
      font-size: 16px;
      color: #666;
      line-height: 1.6;
      margin-bottom: 32px;
      padding: 16px;
      background-color: #f5f5f5;
      border-left: 4px solid #667eea;
      border-radius: 4px;
    }

    .tutorial-steps {
      display: flex;
      flex-direction: column;
      gap: 32px;
    }

    .tutorial-step {
      border: 1px solid #e0e0e0;
      border-radius: 8px;
      overflow: hidden;
      transition: box-shadow 0.3s;
    }

    .tutorial-step:hover {
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    }

    .step-header {
      display: flex;
      align-items: center;
      gap: 16px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
      padding: 20px;
    }

    .step-badge {
      background-color: rgba(255, 255, 255, 0.2);
      color: white;
      font-weight: 600;
      padding: 8px 16px;
      border-radius: 20px;
      font-size: 14px;
    }

    .step-header h2 {
      margin: 0;
      font-size: 20px;
      font-weight: 500;
      display: flex;
      align-items: center;
      gap: 12px;
    }

    .step-header mat-icon {
      font-size: 28px;
      width: 28px;
      height: 28px;
    }

    .step-body {
      padding: 24px;
    }

    .step-body h4 {
      margin: 24px 0 12px 0;
      color: #333;
      font-size: 16px;
      font-weight: 600;
    }

    .step-body ol, .step-body ul {
      margin: 12px 0;
      padding-left: 24px;
    }

    .step-body li {
      margin-bottom: 8px;
      line-height: 1.6;
    }

    .sub-list {
      margin-top: 8px;
      margin-bottom: 12px;
      padding-left: 20px;
    }

    .sub-list li {
      margin-bottom: 4px;
      font-size: 14px;
    }

    .code-example {
      background-color: #1e1e1e;
      color: #d4d4d4;
      padding: 12px 16px;
      border-radius: 4px;
      font-family: 'Courier New', monospace;
      font-size: 13px;
      margin: 12px 0;
      white-space: pre-wrap;
      word-wrap: break-word;
    }

    .example-box {
      background-color: #e3f2fd;
      padding: 16px;
      border-radius: 6px;
      margin-top: 16px;
      border-left: 4px solid #2196f3;
    }

    .example-box strong {
      color: #1976d2;
      display: block;
      margin-bottom: 8px;
    }

    .example-box ul {
      margin: 0;
      padding-left: 20px;
    }

    .tip-box, .warning-box, .success-box {
      display: flex;
      gap: 12px;
      padding: 16px;
      border-radius: 6px;
      margin-top: 16px;
    }

    .tip-box {
      background-color: #fff9c4;
      border-left: 4px solid #fbc02d;
    }

    .tip-box mat-icon {
      color: #f57f17;
      font-size: 24px;
      width: 24px;
      height: 24px;
    }

    .warning-box {
      background-color: #ffebee;
      border-left: 4px solid #f44336;
    }

    .warning-box mat-icon {
      color: #d32f2f;
      font-size: 24px;
      width: 24px;
      height: 24px;
    }

    .success-box {
      background-color: #e8f5e9;
      border-left: 4px solid #4caf50;
    }

    .success-box mat-icon {
      color: #388e3c;
      font-size: 24px;
      width: 24px;
      height: 24px;
    }

    .next-actions {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
      gap: 16px;
      margin-top: 16px;
    }

    .action-card {
      border: 1px solid #e0e0e0;
      border-radius: 8px;
      padding: 20px;
      text-align: center;
      transition: all 0.3s;
      cursor: pointer;
    }

    .action-card:hover {
      background-color: #f5f5f5;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    }

    .action-card mat-icon {
      font-size: 48px;
      width: 48px;
      height: 48px;
      color: #667eea;
      margin-bottom: 12px;
    }

    .action-card h4 {
      margin: 0 0 8px 0;
      color: #333;
      font-size: 16px;
      font-weight: 500;
    }

    .action-card p {
      margin: 0;
      color: #666;
      font-size: 14px;
    }

    .tutorial-footer {
      margin-top: 48px;
      padding: 24px;
      background-color: #f9f9f9;
      border-radius: 8px;
      text-align: center;
    }

    .tutorial-footer h3 {
      margin: 0 0 12px 0;
      color: #333;
      font-size: 18px;
      font-weight: 500;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
    }

    .tutorial-footer p {
      margin: 0;
      color: #666;
      line-height: 1.6;
    }
  `]
})
export class HelpComponent {
}
