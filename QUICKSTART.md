# Quick Start Guide - AIMP

Get the AI-Powered Infrastructure Management Platform running in 5 minutes!

## 🚀 Fast Setup

### Step 1: Install Ollama (2 minutes)

#### macOS/Linux
```bash
curl -fsSL https://ollama.com/install.sh | sh
```

#### Windows
Download from: https://ollama.com/download

### Step 2: Pull LLM Models (3-5 minutes depending on internet)

```bash
# Start Ollama
ollama serve

# In another terminal, pull models
ollama pull llama3.1
ollama pull mistral
ollama pull deepseek-r1

# Verify
ollama list
```

Expected output:
```
NAME              ID              SIZE    MODIFIED
llama3.1:latest   ...             4.7 GB  X minutes ago
mistral:latest    ...             4.1 GB  X minutes ago
deepseek-r1:latest...             8.2 GB  X minutes ago
```

### Step 3: Run the Application (1 minute)

```bash
cd backend
mvn spring-boot:run
```

**Wait for:**
```
╔═══════════════════════════════════════════════════════════════╗
║   AI-Powered Infrastructure Management Platform (AIMP)       ║
║   Application is starting...                                  ║
╚═══════════════════════════════════════════════════════════════╝

Started AimpApplication in X.XXX seconds
```

### Step 4: Test It! (1 minute)

#### Option A: Browser
1. Open: http://localhost:8080/api/actuator/health
2. Should see: `{"status":"UP"}`

#### Option B: Command Line

```bash
# Get auth token
TOKEN=$(curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' \
  | jq -r '.token')

# Generate a playbook with AI!
curl -X POST http://localhost:8080/api/playbooks/generate \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Create an Ansible playbook to restart Tomcat",
    "playbookType": "ANSIBLE",
    "platform": "LINUX"
  }' | jq
```

**You should see AI-generated playbook content!** 🎉

---

## 🎮 Try These Commands

### Chat with AI
```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"message": "How do I configure SSL on Apache?"}' | jq
```

### Register a Server
```bash
curl -X POST http://localhost:8080/api/servers \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "hostname": "web-server-01",
    "ipAddress": "192.168.1.100",
    "platform": "LINUX",
    "operatingSystem": "Ubuntu 22.04",
    "environment": "PROD"
  }' | jq
```

### Get Statistics
```bash
# Playbook statistics
curl http://localhost:8080/api/playbooks/statistics \
  -H "Authorization: Bearer $TOKEN" | jq

# Server statistics
curl http://localhost:8080/api/servers/statistics \
  -H "Authorization: Bearer $TOKEN" | jq

# Execution statistics
curl http://localhost:8080/api/executions/statistics \
  -H "Authorization: Bearer $TOKEN" | jq
```

---

## 🔍 Explore the Platform

### H2 Database Console
1. Open: http://localhost:8080/api/h2-console
2. JDBC URL: `jdbc:h2:file:./data/aimp`
3. Username: `sa`
4. Password: (leave blank)
5. Click "Connect"

**Explore tables**: servers, playbooks, execution_jobs, audit_logs, etc.

### Actuator Endpoints
```bash
# Health
curl http://localhost:8080/api/actuator/health | jq

# Metrics
curl http://localhost:8080/api/actuator/metrics | jq

# Prometheus metrics (for monitoring)
curl http://localhost:8080/api/actuator/prometheus
```

---

## 🎯 Common Use Cases

### Use Case 1: Generate and Validate Playbook

```bash
# 1. Generate
PLAYBOOK=$(curl -X POST http://localhost:8080/api/playbooks/generate \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Install and configure Nginx",
    "playbookType": "ANSIBLE",
    "platform": "LINUX"
  }')

PLAYBOOK_ID=$(echo $PLAYBOOK | jq -r '.data.id')
echo "Created playbook ID: $PLAYBOOK_ID"

# 2. Validate with AI
curl -X POST "http://localhost:8080/api/playbooks/$PLAYBOOK_ID/validate" \
  -H "Authorization: Bearer $TOKEN" | jq

# 3. Publish
curl -X POST "http://localhost:8080/api/playbooks/$PLAYBOOK_ID/publish" \
  -H "Authorization: Bearer $TOKEN" | jq
```

### Use Case 2: Execute Playbook

```bash
# Execute on servers
curl -X POST http://localhost:8080/api/executions \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "playbookId": 1,
    "targetServerIds": [1],
    "variables": {}
  }' | jq

# Get execution status
curl http://localhost:8080/api/executions/active \
  -H "Authorization: Bearer $TOKEN" | jq
```

### Use Case 3: Natural Language Processing

```bash
curl -X POST "http://localhost:8080/api/agents/process?description=Create a playbook to install Docker on Ubuntu" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"platform": "LINUX"}' | jq
```

---

## 🐛 Troubleshooting

### Problem: "Connection refused to Ollama"

**Solution:**
```bash
# Check if Ollama is running
curl http://localhost:11434/api/version

# If not, start it
ollama serve
```

### Problem: "Models not found"

**Solution:**
```bash
ollama list  # Check installed models
ollama pull llama3.1  # Pull missing models
```

### Problem: "JWT token expired"

**Solution:**
```bash
# Get a new token
TOKEN=$(curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' \
  | jq -r '.token')
```

### Problem: "Port 8080 already in use"

**Solution:**
```bash
# Option 1: Kill process on port 8080
lsof -ti:8080 | xargs kill -9  # macOS/Linux
netstat -ano | findstr :8080   # Windows

# Option 2: Change port in application.yml
server:
  port: 8081
```

---

## 📝 Default Credentials

| Username | Password  | Role  |
|----------|-----------|-------|
| admin    | admin123  | ADMIN |

**⚠️ Change these in production!**

---

## 🎓 Next Steps

1. **Read the README**: Complete documentation in `README.md`
2. **Review Architecture**: See `claude.md` for detailed design
3. **API Documentation**: Test all endpoints in `README.md` API section
4. **Build Frontend**: Use Angular to create a UI (future task)

---

## 💡 Tips

### Save your token
```bash
export AIMP_TOKEN="your-jwt-token-here"
curl http://localhost:8080/api/playbooks \
  -H "Authorization: Bearer $AIMP_TOKEN"
```

### Use jq for pretty JSON
```bash
# Install jq
brew install jq  # macOS
apt install jq   # Linux

# Use it
curl http://localhost:8080/api/actuator/health | jq
```

### Watch logs
```bash
tail -f logs/aimp.log
```

---

## 🚀 You're Ready!

The platform is now running with:
- ✅ 6 AI agents (Supervisor, Planning, Generation, Execution, Validation, Monitoring)
- ✅ 3 LLM models (Llama3.1, Mistral, DeepSeek-R1)
- ✅ 20+ REST API endpoints
- ✅ Real-time WebSocket support
- ✅ Enterprise security (JWT + RBAC)
- ✅ Complete audit logging

**Start automating your infrastructure with AI!** 🎉

---

Need help? Check:
- README.md for detailed documentation
- DEVELOPMENT_SUMMARY.md for what's been built
- claude.md for architecture details
