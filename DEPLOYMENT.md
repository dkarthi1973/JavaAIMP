# AIMP Deployment Guide

Complete guide for deploying the AI-Powered Infrastructure Management Platform to production.

## Table of Contents

1. [Prerequisites](#prerequisites)
2. [Backend Deployment](#backend-deployment)
3. [Frontend Deployment](#frontend-deployment)
4. [Ollama Setup](#ollama-setup)
5. [Database Configuration](#database-configuration)
6. [Security Configuration](#security-configuration)
7. [Monitoring & Logging](#monitoring--logging)
8. [Backup & Recovery](#backup--recovery)

## Prerequisites

### System Requirements

**Backend Server:**
- Java 17 or higher
- 4GB RAM minimum (8GB recommended)
- 20GB disk space
- Ubuntu 20.04+ / RHEL 8+ / Windows Server 2019+

**Frontend Server:**
- Node.js 20+
- Nginx or Apache
- 2GB RAM minimum
- 10GB disk space

**Ollama Server:**
- 8GB RAM minimum (16GB recommended for multiple models)
- GPU support optional but recommended
- 50GB disk space for models

### Software Dependencies

```bash
# Backend
- Java 17 JDK
- Maven 3.8+
- Ansible 2.9+ (for Linux playbook execution)
- PowerShell 7+ (for Windows playbook execution)

# Frontend
- Node.js 20+
- npm 9+

# AI/LLM
- Ollama runtime
- Llama 3.1 model (4.7GB)
- Mistral model (4.1GB)
- DeepSeek-R1 model (8GB)
```

## Backend Deployment

### 1. Build the Application

```bash
cd backend
mvn clean package -DskipTests
```

Output: `target/aimp-0.0.1-SNAPSHOT.jar`

### 2. Production Configuration

Create `application-prod.yml`:

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/aimp_db
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    driver-class-name: org.postgresql.Driver

  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        format_sql: false

  ai:
    ollama:
      base-url: http://localhost:11434

  security:
    jwt:
      secret: ${JWT_SECRET}  # Use strong 256-bit secret
      expiration: 86400000   # 24 hours

logging:
  level:
    root: INFO
    com.aimp: DEBUG
  file:
    name: logs/aimp.log
    max-size: 10MB
    max-history: 30
```

### 3. Set Environment Variables

```bash
export DB_USERNAME=aimp_user
export DB_PASSWORD=<strong-password>
export JWT_SECRET=<256-bit-secret-key>
export SPRING_PROFILES_ACTIVE=prod
```

Or create a `.env` file:

```bash
DB_USERNAME=aimp_user
DB_PASSWORD=<strong-password>
JWT_SECRET=<256-bit-secret-key>
SPRING_PROFILES_ACTIVE=prod
```

### 4. Database Setup (PostgreSQL)

```bash
# Install PostgreSQL
sudo apt-get install postgresql postgresql-contrib

# Create database and user
sudo -u postgres psql

CREATE DATABASE aimp_db;
CREATE USER aimp_user WITH ENCRYPTED PASSWORD '<password>';
GRANT ALL PRIVILEGES ON DATABASE aimp_db TO aimp_user;
\q
```

Run schema initialization:

```bash
psql -U aimp_user -d aimp_db -f backend/src/main/resources/schema.sql
```

### 5. Run as Systemd Service (Linux)

Create `/etc/systemd/system/aimp.service`:

```ini
[Unit]
Description=AIMP Backend Service
After=syslog.target network.target

[Service]
User=aimp
Group=aimp
Type=simple
WorkingDirectory=/opt/aimp
ExecStart=/usr/bin/java -jar /opt/aimp/aimp-0.0.1-SNAPSHOT.jar
Restart=always
RestartSec=10

Environment="SPRING_PROFILES_ACTIVE=prod"
Environment="DB_USERNAME=aimp_user"
Environment="DB_PASSWORD=<password>"
Environment="JWT_SECRET=<secret>"

StandardOutput=journal
StandardError=journal
SyslogIdentifier=aimp

[Install]
WantedBy=multi-user.target
```

Enable and start:

```bash
sudo systemctl daemon-reload
sudo systemctl enable aimp
sudo systemctl start aimp
sudo systemctl status aimp
```

### 6. Run as Windows Service

Use [NSSM (Non-Sucking Service Manager)](https://nssm.cc/):

```powershell
# Install NSSM
choco install nssm

# Create service
nssm install AIMP "C:\Program Files\Java\jdk-17\bin\java.exe" ^
  "-jar C:\aimp\aimp-0.0.1-SNAPSHOT.jar"

# Set environment variables
nssm set AIMP AppEnvironmentExtra ^
  SPRING_PROFILES_ACTIVE=prod ^
  DB_USERNAME=aimp_user ^
  DB_PASSWORD=<password> ^
  JWT_SECRET=<secret>

# Start service
nssm start AIMP
```

## Frontend Deployment

### 1. Build for Production

```bash
cd frontend
npm install
npm run build
```

Output: `dist/aimp-frontend/`

### 2. Deploy to Nginx

Install Nginx:

```bash
sudo apt-get install nginx
```

Configure Nginx (`/etc/nginx/sites-available/aimp`):

```nginx
server {
    listen 80;
    server_name aimp.example.com;

    root /var/www/aimp;
    index index.html;

    # Frontend
    location / {
        try_files $uri $uri/ /index.html;
    }

    # Backend API
    location /api/ {
        proxy_pass http://localhost:8080/api/;
        proxy_http_version 1.1;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # WebSocket
    location /ws/ {
        proxy_pass http://localhost:8080/ws/;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

Enable and restart:

```bash
sudo ln -s /etc/nginx/sites-available/aimp /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl restart nginx
```

Copy frontend build:

```bash
sudo mkdir -p /var/www/aimp
sudo cp -r dist/aimp-frontend/* /var/www/aimp/
sudo chown -R www-data:www-data /var/www/aimp
```

### 3. SSL/TLS Configuration (Let's Encrypt)

```bash
# Install Certbot
sudo apt-get install certbot python3-certbot-nginx

# Get certificate
sudo certbot --nginx -d aimp.example.com

# Auto-renewal
sudo certbot renew --dry-run
```

### 4. Deploy to Apache

Install Apache:

```bash
sudo apt-get install apache2
```

Configure Apache (`/etc/apache2/sites-available/aimp.conf`):

```apache
<VirtualHost *:80>
    ServerName aimp.example.com
    DocumentRoot /var/www/aimp

    <Directory /var/www/aimp>
        Options Indexes FollowSymLinks
        AllowOverride All
        Require all granted
    </Directory>

    # Backend API proxy
    ProxyPass /api http://localhost:8080/api
    ProxyPassReverse /api http://localhost:8080/api

    # WebSocket proxy
    ProxyPass /ws ws://localhost:8080/ws
    ProxyPassReverse /ws ws://localhost:8080/ws

    ErrorLog ${APACHE_LOG_DIR}/aimp-error.log
    CustomLog ${APACHE_LOG_DIR}/aimp-access.log combined
</VirtualHost>
```

Enable and restart:

```bash
sudo a2enmod proxy proxy_http proxy_wstunnel rewrite
sudo a2ensite aimp
sudo systemctl restart apache2
```

## Ollama Setup

### 1. Install Ollama

**Linux:**

```bash
curl -fsSL https://ollama.com/install.sh | sh
```

**Windows:**

Download from https://ollama.com/download/windows

### 2. Pull Required Models

```bash
# Pull models
ollama pull llama3.1
ollama pull mistral
ollama pull deepseek-r1

# Verify
ollama list
```

### 3. Configure Ollama Service

**Linux Systemd:**

Edit `/etc/systemd/system/ollama.service`:

```ini
[Service]
Environment="OLLAMA_HOST=0.0.0.0:11434"
Environment="OLLAMA_MAX_LOADED_MODELS=3"
```

Restart:

```bash
sudo systemctl restart ollama
```

### 4. Test Ollama

```bash
curl http://localhost:11434/api/tags
```

## Security Configuration

### 1. Firewall Rules

**UFW (Ubuntu):**

```bash
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
sudo ufw allow 8080/tcp  # Backend (internal only)
sudo ufw allow 11434/tcp # Ollama (internal only)
sudo ufw enable
```

**firewalld (RHEL/CentOS):**

```bash
sudo firewall-cmd --permanent --add-service=http
sudo firewall-cmd --permanent --add-service=https
sudo firewall-cmd --permanent --add-port=8080/tcp
sudo firewall-cmd --reload
```

### 2. JWT Secret Generation

Generate a secure JWT secret:

```bash
openssl rand -base64 64
```

### 3. Database Security

```sql
-- Create read-only user for reporting
CREATE USER aimp_readonly WITH ENCRYPTED PASSWORD '<password>';
GRANT CONNECT ON DATABASE aimp_db TO aimp_readonly;
GRANT SELECT ON ALL TABLES IN SCHEMA public TO aimp_readonly;

-- Revoke unnecessary privileges
REVOKE CREATE ON SCHEMA public FROM PUBLIC;
```

### 4. SSL/TLS for PostgreSQL

Edit `postgresql.conf`:

```ini
ssl = on
ssl_cert_file = '/path/to/server.crt'
ssl_key_file = '/path/to/server.key'
```

Update connection string:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/aimp_db?ssl=true&sslmode=require
```

## Monitoring & Logging

### 1. Application Monitoring

**Prometheus & Grafana:**

Add to `pom.xml`:

```xml
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

Configure prometheus scraping:

```yaml
# prometheus.yml
scrape_configs:
  - job_name: 'aimp'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['localhost:8080']
```

### 2. Log Aggregation

**ELK Stack (Elasticsearch, Logstash, Kibana):**

Configure Logstash input:

```ruby
input {
  file {
    path => "/opt/aimp/logs/aimp.log"
    type => "aimp-backend"
    codec => json
  }
}
```

### 3. Health Checks

Backend health endpoint:

```bash
curl http://localhost:8080/actuator/health
```

Create monitoring script:

```bash
#!/bin/bash
# /opt/aimp/health-check.sh

if ! curl -f http://localhost:8080/actuator/health > /dev/null 2>&1; then
    echo "Backend unhealthy, restarting..."
    sudo systemctl restart aimp
fi
```

Add to crontab:

```bash
*/5 * * * * /opt/aimp/health-check.sh
```

## Backup & Recovery

### 1. Database Backup

**Automated PostgreSQL Backup:**

```bash
#!/bin/bash
# /opt/aimp/backup.sh

BACKUP_DIR="/opt/aimp/backups"
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_FILE="aimp_db_$DATE.sql.gz"

pg_dump -U aimp_user aimp_db | gzip > "$BACKUP_DIR/$BACKUP_FILE"

# Keep only last 30 days
find $BACKUP_DIR -name "aimp_db_*.sql.gz" -mtime +30 -delete
```

Add to crontab:

```bash
0 2 * * * /opt/aimp/backup.sh
```

### 2. Application Backup

```bash
#!/bin/bash
# Backup application files
tar -czf /opt/backups/aimp_app_$(date +%Y%m%d).tar.gz \
    /opt/aimp/aimp-0.0.1-SNAPSHOT.jar \
    /opt/aimp/application-prod.yml
```

### 3. Recovery Procedure

**Database Restore:**

```bash
gunzip -c aimp_db_20250101_020000.sql.gz | psql -U aimp_user aimp_db
```

**Application Restore:**

```bash
sudo systemctl stop aimp
tar -xzf aimp_app_20250101.tar.gz -C /
sudo systemctl start aimp
```

## Docker Deployment (Alternative)

### 1. Backend Dockerfile

```dockerfile
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/aimp-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### 2. Frontend Dockerfile

```dockerfile
FROM node:20 AS build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist/aimp-frontend /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
```

### 3. Docker Compose

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:15
    environment:
      POSTGRES_DB: aimp_db
      POSTGRES_USER: aimp_user
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    volumes:
      - postgres_data:/var/lib/postgresql/data
    ports:
      - "5432:5432"

  ollama:
    image: ollama/ollama:latest
    ports:
      - "11434:11434"
    volumes:
      - ollama_data:/root/.ollama

  backend:
    build: ./backend
    environment:
      SPRING_PROFILES_ACTIVE: prod
      DB_USERNAME: aimp_user
      DB_PASSWORD: ${DB_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
    ports:
      - "8080:8080"
    depends_on:
      - postgres
      - ollama

  frontend:
    build: ./frontend
    ports:
      - "80:80"
    depends_on:
      - backend

volumes:
  postgres_data:
  ollama_data:
```

Run:

```bash
docker-compose up -d
```

## Post-Deployment Checklist

- [ ] Backend service is running
- [ ] Frontend is accessible
- [ ] Ollama models are loaded
- [ ] Database connection is successful
- [ ] JWT authentication works
- [ ] WebSocket connections work
- [ ] SSL/TLS certificates are valid
- [ ] Backups are scheduled
- [ ] Monitoring is configured
- [ ] Logs are being collected
- [ ] Firewall rules are in place
- [ ] Health checks are working

## Troubleshooting

### Backend Won't Start

Check logs:

```bash
sudo journalctl -u aimp -f
```

Common issues:
- Database connection failed
- JWT secret not set
- Ollama not accessible

### Frontend 404 Errors

Check Nginx configuration:

```bash
sudo nginx -t
sudo tail -f /var/log/nginx/error.log
```

### WebSocket Connection Failed

Check proxy configuration and ensure WebSocket upgrade headers are set.

### Ollama Models Not Loading

Check available memory and disk space:

```bash
free -h
df -h
```

## Support & Maintenance

- Regular security updates
- Monitor disk space and logs
- Review access logs for suspicious activity
- Update dependencies periodically
- Test backup restoration regularly

For more information, see the main README.md and QUICKSTART.md files.
