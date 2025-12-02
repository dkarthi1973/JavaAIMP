import { Routes } from '@angular/router';
import { AuthGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./features/auth/login.component').then(m => m.LoginComponent)
  },
  {
    path: 'dashboard',
    loadComponent: () => import('./features/dashboard/dashboard.component').then(m => m.DashboardComponent),
    canActivate: [AuthGuard]
  },
  {
    path: 'chat',
    loadComponent: () => import('./features/chat/chat.component').then(m => m.ChatComponent),
    canActivate: [AuthGuard]
  },
  {
    path: 'playbooks',
    loadComponent: () => import('./features/playbooks/playbook-list.component').then(m => m.PlaybookListComponent),
    canActivate: [AuthGuard]
  },
  {
    path: 'playbooks/generate',
    loadComponent: () => import('./features/playbooks/playbook-generate.component').then(m => m.PlaybookGenerateComponent),
    canActivate: [AuthGuard]
  },
  {
    path: 'playbooks/:id',
    loadComponent: () => import('./features/playbooks/playbook-detail.component').then(m => m.PlaybookDetailComponent),
    canActivate: [AuthGuard]
  },
  {
    path: 'executions',
    loadComponent: () => import('./features/executions/execution-list.component').then(m => m.ExecutionListComponent),
    canActivate: [AuthGuard]
  },
  {
    path: 'executions/new',
    loadComponent: () => import('./features/executions/execution-new.component').then(m => m.ExecutionNewComponent),
    canActivate: [AuthGuard]
  },
  {
    path: 'executions/:jobId',
    loadComponent: () => import('./features/executions/execution-detail.component').then(m => m.ExecutionDetailComponent),
    canActivate: [AuthGuard]
  },
  {
    path: 'servers',
    loadComponent: () => import('./features/servers/server-list.component').then(m => m.ServerListComponent),
    canActivate: [AuthGuard]
  },
  {
    path: 'servers/new',
    loadComponent: () => import('./features/servers/server-form.component').then(m => m.ServerFormComponent),
    canActivate: [AuthGuard]
  },
  {
    path: 'servers/:id',
    loadComponent: () => import('./features/servers/server-form.component').then(m => m.ServerFormComponent),
    canActivate: [AuthGuard]
  },
  {
    path: 'workflows',
    loadComponent: () => import('./features/workflows/workflow-list.component').then(m => m.WorkflowListComponent),
    canActivate: [AuthGuard]
  },
  {
    path: 'help',
    loadComponent: () => import('./features/help/help.component').then(m => m.HelpComponent),
    canActivate: [AuthGuard]
  },
  {
    path: '',
    redirectTo: '/dashboard',
    pathMatch: 'full'
  },
  {
    path: '**',
    redirectTo: '/dashboard'
  }
];
