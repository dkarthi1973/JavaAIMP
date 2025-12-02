# AIMP Frontend

Angular-based frontend for the AI-Powered Infrastructure Management Platform.

## Features

- **Dashboard**: Overview of servers, playbooks, and executions with real-time statistics
- **AI Chat**: Interactive chat interface to communicate with AI agents
- **Playbook Management**: Create, edit, validate, and publish automation playbooks
- **Execution Monitoring**: Track playbook executions in real-time with WebSocket updates
- **Server Management**: Manage infrastructure servers across Linux and Windows platforms
- **Workflow Designer**: Create multi-step automation workflows

## Technology Stack

- **Angular 18**: Modern web framework with standalone components
- **Angular Material**: Material Design UI components
- **RxJS**: Reactive programming for async operations
- **WebSocket (STOMP)**: Real-time updates for executions
- **TypeScript**: Type-safe development

## Prerequisites

- Node.js 20+ and npm
- Angular CLI 18+

## Installation

```bash
cd frontend
npm install
```

## Development Server

Start the development server:

```bash
npm start
```

Navigate to `http://localhost:4200`. The application will automatically reload when you make changes.

The frontend is configured to proxy API requests to the backend server at `http://localhost:8080`.

## Build

Build for production:

```bash
npm run build
```

The build artifacts will be stored in the `dist/` directory.

## Project Structure

```
frontend/
├── src/
│   ├── app/
│   │   ├── core/                    # Core services and guards
│   │   │   ├── guards/              # Route guards (AuthGuard)
│   │   │   ├── interceptors/        # HTTP interceptors (AuthInterceptor)
│   │   │   └── services/            # Core services (AuthService, ApiService, WebSocketService)
│   │   ├── features/                # Feature modules
│   │   │   ├── auth/                # Login component
│   │   │   ├── chat/                # AI chat interface
│   │   │   ├── dashboard/           # Dashboard with statistics
│   │   │   ├── executions/          # Execution list and monitoring
│   │   │   ├── playbooks/           # Playbook management
│   │   │   ├── servers/             # Server management
│   │   │   └── workflows/           # Workflow management
│   │   ├── app.component.ts         # Root component with navigation
│   │   ├── app.routes.ts            # Application routes
│   │   └── app.config.ts            # Application configuration
│   ├── environments/                # Environment configurations
│   ├── index.html                   # Main HTML file
│   ├── main.ts                      # Application entry point
│   └── styles.css                   # Global styles
├── angular.json                     # Angular CLI configuration
├── package.json                     # Dependencies
├── tsconfig.json                    # TypeScript configuration
└── proxy.conf.json                  # Development proxy configuration
```

## Key Features

### Authentication

- JWT-based authentication with token storage
- Route guards to protect authenticated routes
- HTTP interceptor to automatically add auth headers
- Login page with form validation

### Dashboard

- Real-time statistics cards
- Recent executions table
- Pending approvals alerts
- Quick action buttons
- Auto-refresh every 30 seconds

### AI Chat

- Conversational interface with AI agents
- Message history with local storage
- Suggested prompts for quick start
- Typing indicators and animations
- Support for multiple agents (Planning, Execution, Validation, etc.)

### Playbook Management

- List all playbooks with filtering
- Create playbooks manually or generate with AI
- Code editor with syntax highlighting
- AI-powered validation
- Publish workflow with approval
- Clone and version playbooks

### Execution Monitoring

- Real-time execution status via WebSocket
- Progress indicators for running executions
- Approval workflow for sensitive operations
- Execution logs streaming
- Retry failed executions
- Cancel running executions

### Server Management

- Server inventory with platform-specific icons
- Environment-based organization (DEV, QA, UAT, PROD)
- Health check functionality
- Server statistics dashboard

## Configuration

### Environment Files

- `src/environments/environment.ts` - Development configuration
- `src/environments/environment.prod.ts` - Production configuration

Configure the backend API URL:

```typescript
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080',
  wsUrl: 'http://localhost:8080/ws'
};
```

### Proxy Configuration

API and WebSocket requests are proxied through `proxy.conf.json`:

```json
{
  "/api": {
    "target": "http://localhost:8080",
    "secure": false
  },
  "/ws": {
    "target": "http://localhost:8080",
    "ws": true
  }
}
```

## Default Credentials

- **Username**: `admin`
- **Password**: `admin123`

## Running Tests

```bash
npm test
```

## Code Scaffolding

Generate a new component:

```bash
ng generate component component-name
```

Generate a new service:

```bash
ng generate service service-name
```

## Further Help

For more information on Angular CLI, use:

```bash
ng help
```

Or visit the [Angular CLI Documentation](https://angular.io/cli).

## License

This project is part of the AIMP platform.
