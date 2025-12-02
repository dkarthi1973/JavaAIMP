-- AI-Powered Infrastructure Management Platform (AIMP)
-- Database Schema Definition
-- H2 Database

-- ============================================================================
-- Infrastructure Registry Tables
-- ============================================================================

CREATE TABLE IF NOT EXISTS servers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hostname VARCHAR(255) NOT NULL,
    ip_address VARCHAR(45) NOT NULL,
    operating_system VARCHAR(100),
    platform VARCHAR(50) NOT NULL, -- LINUX, WINDOWS
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE, INACTIVE, MAINTENANCE, UNREACHABLE
    environment VARCHAR(50), -- DEV, QA, UAT, PROD
    datacenter VARCHAR(100),
    description TEXT,
    tags VARCHAR(1000), -- JSON array of tags
    metadata TEXT, -- JSON metadata
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    UNIQUE(hostname)
);

CREATE TABLE IF NOT EXISTS middleware (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    server_id BIGINT NOT NULL,
    type VARCHAR(100) NOT NULL, -- TOMCAT, APACHE, WEBLOGIC, NGINX, etc.
    name VARCHAR(255) NOT NULL,
    version VARCHAR(50),
    install_path VARCHAR(500),
    port INTEGER,
    status VARCHAR(50) NOT NULL DEFAULT 'RUNNING',
    configuration TEXT, -- JSON configuration
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (server_id) REFERENCES servers(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS credentials (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    server_id BIGINT,
    credential_type VARCHAR(50) NOT NULL, -- SSH, WINRM, PASSWORD, KEY
    username VARCHAR(255),
    encrypted_value TEXT NOT NULL,
    key_path VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    FOREIGN KEY (server_id) REFERENCES servers(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS server_groups (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS server_group_members (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    group_id BIGINT NOT NULL,
    server_id BIGINT NOT NULL,
    FOREIGN KEY (group_id) REFERENCES server_groups(id) ON DELETE CASCADE,
    FOREIGN KEY (server_id) REFERENCES servers(id) ON DELETE CASCADE,
    UNIQUE(group_id, server_id)
);

-- ============================================================================
-- Playbook Management Tables
-- ============================================================================

CREATE TABLE IF NOT EXISTS playbooks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    content TEXT NOT NULL, -- Ansible YAML content
    playbook_type VARCHAR(50) NOT NULL, -- ANSIBLE, TERRAFORM, POWERSHELL
    category VARCHAR(100), -- ADMINISTRATION, PATCHING, DEPLOYMENT, etc.
    version VARCHAR(50) DEFAULT '1.0.0',
    status VARCHAR(50) NOT NULL DEFAULT 'DRAFT', -- DRAFT, VALIDATED, PUBLISHED, DEPRECATED
    platform VARCHAR(50), -- LINUX, WINDOWS, BOTH
    tags VARCHAR(1000), -- JSON array
    validation_status VARCHAR(50),
    validation_errors TEXT, -- JSON array of errors
    ai_generated BOOLEAN DEFAULT FALSE,
    generation_prompt TEXT, -- Original prompt if AI-generated
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    UNIQUE(name, version)
);

CREATE TABLE IF NOT EXISTS playbook_templates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description TEXT,
    category VARCHAR(100),
    template_content TEXT NOT NULL,
    variables TEXT, -- JSON schema of required variables
    platform VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS playbook_versions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    playbook_id BIGINT NOT NULL,
    version VARCHAR(50) NOT NULL,
    content TEXT NOT NULL,
    changelog TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    FOREIGN KEY (playbook_id) REFERENCES playbooks(id) ON DELETE CASCADE,
    UNIQUE(playbook_id, version)
);

CREATE TABLE IF NOT EXISTS playbook_embeddings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    playbook_id BIGINT NOT NULL,
    embedding_vector BLOB, -- Vector embedding for RAG
    model_name VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (playbook_id) REFERENCES playbooks(id) ON DELETE CASCADE
);

-- ============================================================================
-- Workflow Management Tables
-- ============================================================================

CREATE TABLE IF NOT EXISTS workflows (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    workflow_type VARCHAR(50) NOT NULL, -- SIMPLE, COMPLEX, CONDITIONAL
    definition TEXT NOT NULL, -- JSON workflow definition
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE, INACTIVE, DEPRECATED
    version VARCHAR(50) DEFAULT '1.0.0',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    UNIQUE(name, version)
);

CREATE TABLE IF NOT EXISTS workflow_steps (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    workflow_id BIGINT NOT NULL,
    step_order INTEGER NOT NULL,
    step_name VARCHAR(255) NOT NULL,
    step_type VARCHAR(50) NOT NULL, -- PLAYBOOK, APPROVAL, VALIDATION, CONDITIONAL
    playbook_id BIGINT,
    configuration TEXT, -- JSON configuration
    retry_count INTEGER DEFAULT 0,
    timeout_seconds INTEGER DEFAULT 3600,
    on_failure VARCHAR(50) DEFAULT 'STOP', -- STOP, CONTINUE, ROLLBACK
    FOREIGN KEY (workflow_id) REFERENCES workflows(id) ON DELETE CASCADE,
    FOREIGN KEY (playbook_id) REFERENCES playbooks(id),
    UNIQUE(workflow_id, step_order)
);

CREATE TABLE IF NOT EXISTS workflow_dependencies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    workflow_id BIGINT NOT NULL,
    step_id BIGINT NOT NULL,
    depends_on_step_id BIGINT NOT NULL,
    FOREIGN KEY (workflow_id) REFERENCES workflows(id) ON DELETE CASCADE,
    FOREIGN KEY (step_id) REFERENCES workflow_steps(id) ON DELETE CASCADE,
    FOREIGN KEY (depends_on_step_id) REFERENCES workflow_steps(id) ON DELETE CASCADE
);

-- ============================================================================
-- Execution Management Tables
-- ============================================================================

CREATE TABLE IF NOT EXISTS execution_jobs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id VARCHAR(100) NOT NULL UNIQUE,
    execution_type VARCHAR(50) NOT NULL, -- PLAYBOOK, WORKFLOW, ADHOC
    playbook_id BIGINT,
    workflow_id BIGINT,
    target_servers TEXT NOT NULL, -- JSON array of server IDs
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING', -- PENDING, RUNNING, SUCCESS, FAILED, CANCELLED
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    duration_seconds INTEGER,
    initiated_by VARCHAR(100),
    approval_status VARCHAR(50), -- PENDING_APPROVAL, APPROVED, REJECTED, NOT_REQUIRED
    approved_by VARCHAR(100),
    approved_at TIMESTAMP,
    variables TEXT, -- JSON of execution variables
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (playbook_id) REFERENCES playbooks(id),
    FOREIGN KEY (workflow_id) REFERENCES workflows(id)
);

CREATE TABLE IF NOT EXISTS workflow_executions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    execution_job_id BIGINT NOT NULL,
    workflow_id BIGINT NOT NULL,
    current_step_id BIGINT,
    status VARCHAR(50) NOT NULL,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    FOREIGN KEY (execution_job_id) REFERENCES execution_jobs(id) ON DELETE CASCADE,
    FOREIGN KEY (workflow_id) REFERENCES workflows(id),
    FOREIGN KEY (current_step_id) REFERENCES workflow_steps(id)
);

CREATE TABLE IF NOT EXISTS workflow_step_executions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    workflow_execution_id BIGINT NOT NULL,
    step_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    output TEXT,
    error TEXT,
    retry_attempt INTEGER DEFAULT 0,
    FOREIGN KEY (workflow_execution_id) REFERENCES workflow_executions(id) ON DELETE CASCADE,
    FOREIGN KEY (step_id) REFERENCES workflow_steps(id)
);

CREATE TABLE IF NOT EXISTS execution_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id VARCHAR(100) NOT NULL,
    server_id BIGINT,
    log_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    log_level VARCHAR(20), -- DEBUG, INFO, WARN, ERROR
    message TEXT NOT NULL,
    source VARCHAR(100), -- ANSIBLE, TERRAFORM, AGENT, SYSTEM
    FOREIGN KEY (server_id) REFERENCES servers(id)
);

CREATE TABLE IF NOT EXISTS execution_results (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id VARCHAR(100) NOT NULL,
    server_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL, -- SUCCESS, FAILED, SKIPPED
    output TEXT,
    error TEXT,
    return_code INTEGER,
    execution_time_ms INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (server_id) REFERENCES servers(id)
);

CREATE TABLE IF NOT EXISTS execution_metrics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id VARCHAR(100) NOT NULL,
    metric_name VARCHAR(100) NOT NULL,
    metric_value DECIMAL(20, 4),
    unit VARCHAR(50),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- Governance & Audit Tables
-- ============================================================================

CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(100) NOT NULL,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100),
    entity_id VARCHAR(100),
    status VARCHAR(50) NOT NULL, -- SUCCESS, FAILED
    ip_address VARCHAR(45),
    details TEXT, -- JSON details
    result TEXT,
    error TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS policies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description TEXT,
    policy_type VARCHAR(50) NOT NULL, -- APPROVAL, VALIDATION, SECURITY, COMPLIANCE
    rules TEXT NOT NULL, -- JSON rules definition
    enforcement VARCHAR(50) NOT NULL DEFAULT 'STRICT', -- STRICT, WARN, DISABLED
    applicable_to VARCHAR(100), -- Entity type this policy applies to
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS approvals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_type VARCHAR(50) NOT NULL, -- EXECUTION, PLAYBOOK_PUBLISH, etc.
    request_id VARCHAR(100) NOT NULL,
    requester VARCHAR(100) NOT NULL,
    approvers TEXT NOT NULL, -- JSON array of approvers
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, REJECTED, CANCELLED
    risk_level VARCHAR(50), -- LOW, MEDIUM, HIGH, CRITICAL
    details TEXT,
    approval_comments TEXT,
    approved_by VARCHAR(100),
    approved_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- User Management & RBAC Tables
-- ============================================================================

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255), -- For local auth
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    enabled BOOLEAN DEFAULT TRUE,
    account_locked BOOLEAN DEFAULT FALSE,
    last_login TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description TEXT,
    permissions TEXT NOT NULL, -- JSON array of permissions
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS user_roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    assigned_by VARCHAR(100),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    UNIQUE(user_id, role_id)
);

-- ============================================================================
-- Monitoring & Analytics Tables
-- ============================================================================

CREATE TABLE IF NOT EXISTS metrics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    metric_type VARCHAR(50) NOT NULL, -- SERVER, EXECUTION, SYSTEM
    metric_name VARCHAR(100) NOT NULL,
    metric_value DECIMAL(20, 4),
    unit VARCHAR(50),
    server_id BIGINT,
    tags TEXT, -- JSON tags
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (server_id) REFERENCES servers(id)
);

CREATE TABLE IF NOT EXISTS alerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    alert_type VARCHAR(50) NOT NULL, -- EXECUTION_FAILED, SERVER_DOWN, THRESHOLD_EXCEEDED
    severity VARCHAR(20) NOT NULL, -- INFO, WARNING, ERROR, CRITICAL
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'OPEN', -- OPEN, ACKNOWLEDGED, RESOLVED
    entity_type VARCHAR(100),
    entity_id VARCHAR(100),
    acknowledged_by VARCHAR(100),
    acknowledged_at TIMESTAMP,
    resolved_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS dashboards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    user_id BIGINT NOT NULL,
    configuration TEXT NOT NULL, -- JSON dashboard configuration
    is_default BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ============================================================================
-- Agent System Tables
-- ============================================================================

CREATE TABLE IF NOT EXISTS agent_contexts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    agent_id VARCHAR(100) NOT NULL UNIQUE,
    agent_type VARCHAR(50) NOT NULL, -- SUPERVISOR, PLANNING, EXECUTION, etc.
    context_data TEXT, -- JSON context
    memory TEXT, -- JSON memory
    state VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS agent_messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    from_agent VARCHAR(100) NOT NULL,
    to_agent VARCHAR(100) NOT NULL,
    message_type VARCHAR(50) NOT NULL,
    content TEXT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'SENT',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    delivered_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS agent_tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id VARCHAR(100) NOT NULL UNIQUE,
    agent_id VARCHAR(100) NOT NULL,
    task_type VARCHAR(50) NOT NULL,
    description TEXT,
    input_data TEXT, -- JSON input
    output_data TEXT, -- JSON output
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- Indexes for Performance
-- ============================================================================

CREATE INDEX idx_servers_status ON servers(status);
CREATE INDEX idx_servers_platform ON servers(platform);
CREATE INDEX idx_servers_environment ON servers(environment);
CREATE INDEX idx_playbooks_status ON playbooks(status);
CREATE INDEX idx_playbooks_type ON playbooks(playbook_type);
CREATE INDEX idx_execution_jobs_status ON execution_jobs(status);
CREATE INDEX idx_execution_jobs_job_id ON execution_jobs(job_id);
CREATE INDEX idx_execution_logs_job_id ON execution_logs(job_id);
CREATE INDEX idx_audit_logs_user_id ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_timestamp ON audit_logs(timestamp);
CREATE INDEX idx_metrics_timestamp ON metrics(timestamp);
CREATE INDEX idx_alerts_status ON alerts(status);

-- ============================================================================
-- Insert Default Data
-- ============================================================================

-- Default Roles
INSERT INTO roles (name, description, permissions) VALUES
('ADMIN', 'Administrator with full access', '["*"]'),
('OPERATOR', 'Operator who can execute playbooks and workflows', '["execute:*", "view:*"]'),
('DEVELOPER', 'Developer who can create and manage playbooks', '["playbook:*", "view:*"]'),
('VIEWER', 'Read-only access', '["view:*"]');

-- Default Admin User (password: admin123)
INSERT INTO users (username, email, password_hash, first_name, last_name) VALUES
('admin', 'admin@aimp.local', '$2a$10$N9qo8uLOickgx2ZMRZoMye1VwCw6T73gdSZlNyc7J6J8M9L6kKlBS', 'System', 'Administrator');

-- Assign Admin Role
INSERT INTO user_roles (user_id, role_id, assigned_by) VALUES
(1, 1, 'SYSTEM');

-- Default Policies
INSERT INTO policies (name, description, policy_type, rules, enforcement, applicable_to) VALUES
('Production Approval Required', 'All executions targeting production require approval', 'APPROVAL', '{"environment": "PROD", "require_approval": true}', 'STRICT', 'EXECUTION'),
('Security Scan Required', 'All playbooks must pass security scan before publishing', 'SECURITY', '{"security_scan": true, "block_hardcoded_credentials": true}', 'STRICT', 'PLAYBOOK'),
('Change Window Enforcement', 'Executions only allowed during change windows', 'COMPLIANCE', '{"change_window_only": true, "windows": [{"day": "Saturday", "start": "02:00", "end": "06:00"}]}', 'WARN', 'EXECUTION');

-- Sample Playbook Templates
INSERT INTO playbook_templates (name, description, category, template_content, platform) VALUES
('Tomcat Restart', 'Template for restarting Tomcat server', 'ADMINISTRATION',
'---
- name: Restart Tomcat Server
  hosts: "{{ target_hosts }}"
  become: yes
  tasks:
    - name: Stop Tomcat
      systemd:
        name: tomcat
        state: stopped
    - name: Wait for Tomcat to stop
      wait_for:
        port: 8080
        state: stopped
        timeout: 60
    - name: Start Tomcat
      systemd:
        name: tomcat
        state: started
    - name: Wait for Tomcat to start
      wait_for:
        port: 8080
        state: started
        timeout: 120
', 'LINUX');

COMMIT;
