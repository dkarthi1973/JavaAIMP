# AI-Powered Infrastructure Management Platform (AIMP)

## 🚀 Overview

AIMP is a next-generation, AI-powered infrastructure management platform that unifies server administration, middleware patching, and infrastructure automation into a single intelligent system. Built with **Spring Boot 3**, **Spring AI**, **Ollama**, and **Angular**, it leverages **multi-agent orchestration** with LLMs (Llama3.1, Mistral, DeepSeek-R1) to provide intelligent automation, playbook generation, and predictive analytics.

## ✨ Key Features

### 🤖 **Multi-Agent AI System**
- **Supervisor Agent**: Orchestrates all other agents using hierarchical team pattern
- **Planning Agent**: Creates execution plans using ReAct (Reason + Act) pattern
- **Playbook Generation Agent**: Generates Ansible/Terraform/PowerShell playbooks using Agentic RAG
- **Execution Agent**: Executes automation tasks across Linux/Windows servers
- **Validation Agent**: Validates playbooks using CRAG with self-reflection
- **Monitoring Agent**: Real-time monitoring with predictive analytics

### 📝 **Intelligent Playbook Generation**
- AI-powered playbook creation from natural language
- Support for Ansible, Terraform, and PowerShell
- Retrieval-Augmented Generation (RAG) from template library
- Automatic validation and security scanning
- Best practices enforcement

### 🔄 **Infrastructure as Code**
- Version-controlled playbook repository
- Git integration for change tracking
- Template library management
- Playbook versioning and history

### 🎯 **Workflow Orchestration**
- Multi-step workflow definitions
- Pre-checks and post-validations
- Conditional execution
- Approval gates (Human-in-the-Loop)
- Rollback capabilities

### 🛡️ **Enterprise Governance**
- Complete audit trail
- Role-Based Access Control (RBAC)
- Policy enforcement
- Approval workflows
- Compliance reporting

### 📊 **Real-Time Monitoring**
- Live execution tracking via WebSocket
- Health monitoring with AI-powered predictions
- Performance metrics and analytics
- Alerting and notifications

### 🌐 **Cross-Platform Support**
- Linux servers (RHEL, CentOS, Ubuntu)
- Windows servers (PowerShell/WinRM)
- Multi-cloud and on-premise

## 🏗️ Architecture

### System Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                    Angular Frontend (Material UI)                │
│                  WebSocket + REST API Integration                │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                   Spring Boot REST API + WebSocket              │
│           Security (JWT) + Actuator + Prometheus                │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                   Multi-Agent Orchestration Layer               │
│  ┌────────────┐  ┌──────────┐  ┌──────────┐  ┌──────────────┐ │
│  │ Supervisor │──│ Planning │──│ Playbook │──│  Validation  │ │
│  │   Agent    │  │  Agent   │  │    Gen   │  │    Agent     │ │
│  └────────────┘  └──────────┘  └──────────┘  └──────────────┘ │
│  ┌────────────┐  ┌──────────────────────────────────────────┐ │
│  │ Execution  │  │          Monitoring Agent                 │ │
│  │   Agent    │  │                                           │ │
│  └────────────┘  └──────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      Service Layer                              │
│  Playbook │ Execution │ Workflow │ Server │ Agent │ Audit      │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│              H2 Database (JPA + R2DBC Async)                    │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│           Execution Engines: Ansible │ Terraform │ PowerShell   │
└─────────────────────────────────────────────────────────────────┘
```

### Multi-Agent Architecture

```
                     SupervisorAgent
                     (Orchestrator)
                           │
        ┌──────────────────┼──────────────────┐
        │                  │                  │
   PlanningAgent    PlaybookGenAgent    ValidationAgent
   (ReAct)          (Agentic RAG)       (CRAG + Reflection)
        │                  │                  │
        └──────────────────┼──────────────────┘
                           │
                ┌──────────┴──────────┐
                │                     │
          ExecutionAgent      MonitoringAgent
          (Executor)          (Predictive)
```

## 🛠️ Technology Stack

### Backend
- **Java 17**
- **Spring Boot 3.2**
- **Spring AI** (Ollama integration)
- **Spring Security** (JWT authentication)
- **Spring Data JPA + R2DBC** (Async database access)
- **H2 Database** (embedded, can migrate to PostgreSQL/MySQL)
- **Maven** (build tool)
- **WebSocket** (real-time updates)
- **Spring Boot Actuator** (monitoring)
- **Prometheus** (metrics)

### AI/LLM
- **Ollama** (local LLM runtime)
- **Llama3.1** (general-purpose reasoning)
- **Mistral** (code generation)
- **DeepSeek-R1** (complex planning)

### Frontend (Planned)
- **Angular 18+**
- **Angular Material**
- **RxJS** (reactive programming)
- **Socket.IO** (WebSocket client)
- **D3.js** (visualizations)

### Infrastructure
- **Ansible** (Linux automation)
- **Terraform** (IaC - future)
- **PowerShell/WinRM** (Windows automation)

## 📋 Prerequisites

### Required
1. **Java 17+**
2. **Maven 3.8+**
3. **Ollama** (for LLM models)
4. **Git**

### Optional
- **Ansible** (for execution)
- **Docker** (for containerization)
- **Node.js 18+** (for Angular frontend)

## 🚀 Quick Start

### 1. Install Ollama and LLM Models

```bash
# Install Ollama (macOS/Linux)
curl -fsSL https://ollama.com/install.sh | sh

# Windows: Download from https://ollama.com/download

# Pull required models
ollama pull llama3.1
ollama pull mistral
ollama pull deepseek-r1

# Verify models
ollama list
```

### 2. Clone Repository

```bash
git clone <repository-url>
cd javaintelligentplatform
```

### 3. Configure Application

Edit `backend/src/main/resources/application.yml`:

```yaml
spring:
  ai:
    ollama:
      base-url: http://localhost:11434  # Change if Ollama runs elsewhere

  security:
    jwt:
      secret: YourSuperSecretKeyHere  # Change in production!
```

### 4. Build and Run

```bash
cd backend

# Build
mvn clean install

# Run
mvn spring-boot:run

# Or using JAR
java -jar target/infrastructure-platform-1.0.0-SNAPSHOT.jar
```

Application will start on **http://localhost:8080/api**

### 5. Access H2 Console

- URL: http://localhost:8080/api/h2-console
- JDBC URL: `jdbc:h2:file:./data/aimp`
- Username: `sa`
- Password: (leave blank)

### 6. Test API

```bash
# Health check
curl http://localhost:8080/api/actuator/health

# Login (default admin user)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# Get playbooks (use JWT token from login)
curl http://localhost:8080/api/playbooks \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## 📚 API Documentation

### Authentication

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIs...",
  "type": "Bearer",
  "username": "admin",
  "roles": ["ADMIN"]
}
```

### Playbooks

#### Get All Playbooks
```http
GET /api/playbooks
Authorization: Bearer {token}
```

#### Generate Playbook with AI
```http
POST /api/playbooks/generate
Authorization: Bearer {token}
Content-Type: application/json

{
  "description": "Create an Ansible playbook to restart Tomcat on production servers",
  "playbookType": "ANSIBLE",
  "platform": "LINUX",
  "action": "RESTART",
  "targetService": "Tomcat",
  "variables": {
    "tomcat_home": "/opt/tomcat",
    "service_name": "tomcat9"
  }
}
```

#### Validate Playbook
```http
POST /api/playbooks/{id}/validate
Authorization: Bearer {token}
```

#### Publish Playbook
```http
POST /api/playbooks/{id}/publish
Authorization: Bearer {token}
```

### Executions

#### Execute Playbook
```http
POST /api/executions
Authorization: Bearer {token}
Content-Type: application/json

{
  "playbookId": 1,
  "targetServerIds": [1, 2, 3],
  "variables": {
    "key": "value"
  }
}
```

#### Get Active Executions
```http
GET /api/executions/active
Authorization: Bearer {token}
```

#### Get Execution Health
```http
GET /api/executions/{jobId}/health
Authorization: Bearer {token}
```

### Servers

#### Register Server
```http
POST /api/servers
Authorization: Bearer {token}
Content-Type: application/json

{
  "hostname": "web-server-01",
  "ipAddress": "192.168.1.100",
  "platform": "LINUX",
  "operatingSystem": "Ubuntu 22.04",
  "environment": "PROD",
  "description": "Production web server"
}
```

#### Get Server Statistics
```http
GET /api/servers/statistics
Authorization: Bearer {token}
```

### AI Agents

#### Chat with AI
```http
POST /api/agents/chat
Authorization: Bearer {token}
Content-Type: application/json

{
  "message": "How do I configure SSL on Apache?",
  "conversationId": "conv-123"
}
```

#### Process Natural Language Request
```http
POST /api/agents/process?description=Create a playbook to install Nginx
Authorization: Bearer {token}
Content-Type: application/json

{
  "platform": "LINUX",
  "environment": "PROD"
}
```

## 🔌 WebSocket Real-Time Updates

### Connect to WebSocket

```javascript
const socket = new SockJS('http://localhost:8080/api/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function(frame) {
  console.log('Connected: ' + frame);

  // Subscribe to execution updates
  stompClient.subscribe('/topic/executions/{executionId}', function(message) {
    const update = JSON.parse(message.body);
    console.log('Execution update:', update);
  });

  // Subscribe to log entries
  stompClient.subscribe('/topic/executions/{executionId}/logs', function(message) {
    const log = JSON.parse(message.body);
    console.log('Log:', log.message);
  });
});
```

## 🔒 Security

### Default Users

| Username | Password  | Role  |
|----------|-----------|-------|
| admin    | admin123  | ADMIN |

**⚠️ IMPORTANT**: Change default passwords in production!

### Roles and Permissions

- **ADMIN**: Full system access
- **OPERATOR**: Can execute playbooks and view logs
- **DEVELOPER**: Can create/edit playbooks and workflows
- **VIEWER**: Read-only access

### JWT Configuration

Configure JWT secret in `application.yml`:

```yaml
spring:
  security:
    jwt:
      secret: ${JWT_SECRET:YourSecretKeyHere}
      expiration: 86400000  # 24 hours
```

## 📊 Monitoring

### Actuator Endpoints

- **Health**: http://localhost:8080/api/actuator/health
- **Metrics**: http://localhost:8080/api/actuator/metrics
- **Prometheus**: http://localhost:8080/api/actuator/prometheus
- **Info**: http://localhost:8080/api/actuator/info

### Metrics

The platform exposes Prometheus-compatible metrics:

- Execution counts and success rates
- Agent performance metrics
- Database connection pool stats
- JVM metrics

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=PlaybookServiceTest

# Generate coverage report
mvn jacoco:report
```

## 📦 Project Structure

```
javaintelligentplatform/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/aimp/
│   │   │   │   ├── AimpApplication.java
│   │   │   │   ├── agent/
│   │   │   │   │   ├── core/           # Agent interfaces
│   │   │   │   │   ├── orchestration/  # A2A, MCP
│   │   │   │   │   └── specialized/    # 6 specialized agents
│   │   │   │   ├── api/
│   │   │   │   │   ├── controller/     # REST controllers
│   │   │   │   │   └── dto/            # DTOs
│   │   │   │   ├── config/             # Spring configurations
│   │   │   │   ├── domain/
│   │   │   │   │   ├── model/          # JPA entities
│   │   │   │   │   └── repository/     # Repositories
│   │   │   │   ├── security/           # JWT, auth
│   │   │   │   ├── service/            # Business logic
│   │   │   │   └── websocket/          # WebSocket handlers
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── schema.sql
│   │   └── test/
│   └── pom.xml
├── frontend/ (to be implemented)
├── docs/
│   └── architecture.md
└── README.md
```

## 🔧 Configuration

### Database

Default: H2 (embedded)

To use PostgreSQL:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/aimp
    username: your_username
    password: your_password
  jpa:
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
```

### Ollama Models

Configure in `application.yml`:

```yaml
aimp:
  llm:
    models:
      llama:
        name: llama3.1
        temperature: 0.7
      mistral:
        name: mistral
        temperature: 0.5
      deepseek:
        name: deepseek-r1
        temperature: 0.6
```

## 📖 Usage Examples

### Example 1: Generate and Execute Playbook

```bash
# 1. Generate playbook
curl -X POST http://localhost:8080/api/playbooks/generate \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Install and configure Nginx web server",
    "playbookType": "ANSIBLE",
    "platform": "LINUX"
  }'

# 2. Validate playbook
curl -X POST http://localhost:8080/api/playbooks/1/validate \
  -H "Authorization: Bearer $TOKEN"

# 3. Publish playbook
curl -X POST http://localhost:8080/api/playbooks/1/publish \
  -H "Authorization: Bearer $TOKEN"

# 4. Execute on servers
curl -X POST http://localhost:8080/api/executions \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "playbookId": 1,
    "targetServerIds": [1, 2, 3]
  }'
```

### Example 2: Chat with AI Assistant

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "message": "How can I automate certificate renewal for Apache servers?",
    "conversationId": "conv-001"
  }'
```

## 🐛 Troubleshooting

### Ollama Connection Issues

```bash
# Check Ollama is running
curl http://localhost:11434/api/version

# Restart Ollama
ollama serve
```

### Database Issues

```bash
# Check H2 database file
ls -lh data/aimp.mv.db

# Delete and reinitialize
rm -rf data/
# Restart application
```

### JWT Issues

- Ensure JWT secret is set correctly
- Check token expiration
- Verify Authorization header format: `Bearer {token}`

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

This project is licensed under the MIT License.

## 👥 Team

- **Architecture**: Multi-Agent AI System
- **Backend**: Spring Boot + Spring AI
- **AI/LLM**: Ollama (Llama3.1, Mistral, DeepSeek-R1)
- **Frontend**: Angular (planned)

## 🗺️ Roadmap

### Phase 1 ✅ (Current)
- ✅ Core backend infrastructure
- ✅ Multi-agent framework
- ✅ Playbook generation
- ✅ Validation with CRAG
- ✅ REST API
- ✅ WebSocket support

### Phase 2 🚧 (Next)
- Angular frontend
- Advanced workflow designer
- Terraform integration
- Vector store for RAG
- Advanced monitoring dashboard

### Phase 3 📅 (Future)
- Multi-cloud support (AWS, Azure, GCP)
- Kubernetes integration
- Advanced ML models
- Plugin system
- Mobile app

## 📞 Support

For issues and questions:
- GitHub Issues: [Link to issues]
- Documentation: See `docs/` folder
- Email: support@aimp.example.com

---

**Built with ❤️ using Spring Boot, Spring AI, and Ollama**
