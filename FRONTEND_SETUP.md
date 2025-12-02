# Frontend Setup Guide

Complete guide to set up and run the AIMP Angular frontend.

## Prerequisites

Before you begin, ensure you have:

1. **Node.js 20+** installed
   ```bash
   node --version  # Should be 20.x or higher
   ```

2. **npm** package manager
   ```bash
   npm --version  # Should be 9.x or higher
   ```

3. **Angular CLI** (optional but recommended)
   ```bash
   npm install -g @angular/cli@18
   ```

4. **Backend server** running on `http://localhost:8080`

## Quick Start

### 1. Navigate to Frontend Directory

```bash
cd frontend
```

### 2. Install Dependencies

```bash
npm install
```

This will install all required packages including:
- Angular 18 framework
- Angular Material UI components
- RxJS for reactive programming
- WebSocket libraries (STOMP)
- UUID library for unique IDs

### 3. Start Development Server

```bash
npm start
```

Or using Angular CLI:

```bash
ng serve
```

The application will be available at:
- **Frontend**: http://localhost:4200
- **API Proxy**: http://localhost:4200/api → http://localhost:8080/api
- **WebSocket**: http://localhost:4200/ws → http://localhost:8080/ws

### 4. Login

Navigate to http://localhost:4200 and login with:
- **Username**: `admin`
- **Password**: `admin123`

## Project Structure

```
frontend/
├── src/
│   ├── app/
│   │   ├── core/                      # Core functionality
│   │   │   ├── guards/
│   │   │   │   └── auth.guard.ts      # Route protection
│   │   │   ├── interceptors/
│   │   │   │   └── auth.interceptor.ts # JWT token injection
│   │   │   └── services/
│   │   │       ├── auth.service.ts    # Authentication logic
│   │   │       ├── api.service.ts     # API communication
│   │   │       └── websocket.service.ts # Real-time updates
│   │   │
│   │   ├── features/                  # Feature modules
│   │   │   ├── auth/
│   │   │   │   └── login.component.ts # Login page
│   │   │   ├── dashboard/
│   │   │   │   └── dashboard.component.ts # Main dashboard
│   │   │   ├── chat/
│   │   │   │   └── chat.component.ts  # AI chat interface
│   │   │   ├── playbooks/
│   │   │   │   ├── playbook-list.component.ts   # Playbook listing
│   │   │   │   └── playbook-detail.component.ts # Playbook editor
│   │   │   ├── executions/
│   │   │   │   └── execution-list.component.ts  # Execution monitoring
│   │   │   ├── servers/
│   │   │   │   └── server-list.component.ts     # Server management
│   │   │   └── workflows/
│   │   │       └── workflow-list.component.ts   # Workflow designer
│   │   │
│   │   ├── app.component.ts           # Root component
│   │   ├── app.routes.ts              # Routing configuration
│   │   └── app.config.ts              # App configuration
│   │
│   ├── environments/                  # Environment configs
│   │   ├── environment.ts             # Development
│   │   └── environment.prod.ts        # Production
│   │
│   ├── index.html                     # Main HTML
│   ├── main.ts                        # App bootstrap
│   └── styles.css                     # Global styles
│
├── angular.json                       # Angular CLI config
├── package.json                       # Dependencies
├── tsconfig.json                      # TypeScript config
├── tsconfig.app.json                  # App-specific TS config
└── proxy.conf.json                    # Dev proxy config
```

## Key Features & Usage

### 1. Dashboard

**URL**: `/dashboard`

Features:
- Server statistics (Total, Active, Offline)
- Playbook statistics (Total, Published)
- Execution statistics (Running, Success Rate)
- Recent executions table
- Pending approvals alerts
- Quick action buttons

### 2. AI Chat

**URL**: `/chat`

Features:
- Interactive chat with AI agents
- Suggested prompts for quick start
- Message history persistence
- Real-time responses
- Support for multiple agent types

Example prompts:
```
- "Generate a playbook to deploy an application"
- "Show me all running executions"
- "List all servers and their status"
- "Help me troubleshoot a failed execution"
```

### 3. Playbook Management

**URL**: `/playbooks`

Features:
- View all playbooks
- Create playbooks manually
- Generate playbooks with AI
- Edit playbook content
- Validate playbooks
- Publish playbooks
- Clone existing playbooks

Workflow:
1. Click "Generate with AI" or "Create Manually"
2. Fill in playbook details
3. Write/generate playbook content
4. Validate the playbook
5. Publish when ready

### 4. Execution Monitoring

**URL**: `/executions`

Features:
- Real-time execution updates via WebSocket
- Execution statistics dashboard
- Running executions with progress bars
- Pending approvals
- Execution logs streaming
- Cancel running executions
- Retry failed executions

### 5. Server Management

**URL**: `/servers`

Features:
- Server inventory
- Platform-specific icons (Linux/Windows)
- Environment categorization (DEV, QA, UAT, PROD)
- Server health checks
- Add/Edit/Delete servers

### 6. Workflow Designer

**URL**: `/workflows`

Features:
- Multi-step workflow creation
- Step ordering and dependencies
- Workflow execution
- Workflow templates

## Configuration

### Backend API URL

Edit `src/environments/environment.ts`:

```typescript
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080',  // Change if backend is on different port
  wsUrl: 'http://localhost:8080/ws'
};
```

### Proxy Configuration

Edit `proxy.conf.json` if backend URL changes:

```json
{
  "/api": {
    "target": "http://localhost:8080",
    "secure": false,
    "changeOrigin": true
  },
  "/ws": {
    "target": "http://localhost:8080",
    "ws": true
  }
}
```

## Building for Production

### 1. Production Build

```bash
npm run build
```

Or:

```bash
ng build --configuration production
```

Output will be in `dist/aimp-frontend/`

### 2. Optimizations Applied

- Ahead-of-Time (AOT) compilation
- Tree shaking
- Minification
- Bundle optimization
- Output hashing for cache busting

### 3. Serve Production Build

```bash
cd dist/aimp-frontend
npx http-server -p 4200
```

Or deploy to:
- Nginx
- Apache
- Cloud platforms (AWS S3, Azure Static Web Apps, Netlify, Vercel)

## Development Commands

```bash
# Install dependencies
npm install

# Start dev server
npm start

# Build for production
npm run build

# Run tests
npm test

# Lint code
npm run lint

# Watch mode (auto-rebuild)
npm run watch

# Generate component
ng generate component features/my-component

# Generate service
ng generate service core/services/my-service
```

## Troubleshooting

### Port Already in Use

If port 4200 is already in use:

```bash
ng serve --port 4201
```

### CORS Issues

Ensure proxy configuration is correct in `proxy.conf.json` and backend allows CORS.

### WebSocket Connection Failed

1. Check backend WebSocket is running on `/ws` endpoint
2. Verify proxy configuration for WebSocket
3. Check browser console for errors

### Module Not Found

```bash
# Clear node_modules and reinstall
rm -rf node_modules package-lock.json
npm install
```

### TypeScript Errors

```bash
# Ensure TypeScript version matches Angular version
npm install typescript@~5.4.0
```

## Performance Tips

### 1. Lazy Loading

Routes are already configured with lazy loading:

```typescript
{
  path: 'chat',
  loadComponent: () => import('./features/chat/chat.component')
    .then(m => m.ChatComponent)
}
```

### 2. Change Detection

Components use `OnPush` change detection where applicable for better performance.

### 3. WebSocket Management

WebSocket connections are properly managed:
- Connect on component init
- Disconnect on component destroy
- Reuse existing connections

### 4. Bundle Size

Monitor bundle size:

```bash
ng build --stats-json
npx webpack-bundle-analyzer dist/aimp-frontend/stats.json
```

## Testing

### Unit Tests

```bash
npm test
```

Uses Jasmine and Karma.

### End-to-End Tests

```bash
npm run e2e
```

## Browser Support

- Chrome (latest)
- Firefox (latest)
- Safari (latest)
- Edge (latest)

## Next Steps

1. **Explore the Dashboard**: Get an overview of your infrastructure
2. **Chat with AI**: Try generating a playbook using natural language
3. **Manage Playbooks**: Create and edit automation playbooks
4. **Monitor Executions**: Track playbook execution in real-time
5. **Add Servers**: Register your infrastructure servers

## Additional Resources

- [Angular Documentation](https://angular.io/docs)
- [Angular Material](https://material.angular.io/)
- [RxJS Documentation](https://rxjs.dev/)
- [STOMP over WebSocket](https://stomp-js.github.io/)

## Support

For issues or questions:
1. Check the backend logs: `backend/logs/application.log`
2. Check browser console for frontend errors
3. Review the main README.md for system architecture

## License

Part of the AIMP platform.
