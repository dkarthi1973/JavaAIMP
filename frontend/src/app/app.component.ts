import { Component, ViewChild } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatSidenavModule, MatDrawer } from '@angular/material/sidenav';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatListModule } from '@angular/material/list';
import { CommonModule } from '@angular/common';
import { AuthService } from './core/services/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    CommonModule,
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatToolbarModule,
    MatSidenavModule,
    MatIconModule,
    MatButtonModule,
    MatListModule
  ],
  template: `
    <div class="app-container">
      <mat-toolbar color="primary" class="app-toolbar">
        <button mat-icon-button (click)="drawer.toggle()" *ngIf="isAuthenticated()">
          <mat-icon>menu</mat-icon>
        </button>
        <span class="app-title">AIMP - AI-Powered Infrastructure Management</span>
        <span class="spacer"></span>
        <button mat-button *ngIf="isAuthenticated()" (click)="logout()">
          <mat-icon>logout</mat-icon>
          Logout
        </button>
      </mat-toolbar>

      <mat-drawer-container class="app-sidenav-container" autosize>
        <mat-drawer #drawer class="app-sidenav" mode="side" opened *ngIf="isAuthenticated()">
          <mat-nav-list>
            <a mat-list-item routerLink="/dashboard" routerLinkActive="active">
              <mat-icon matListItemIcon>dashboard</mat-icon>
              <span matListItemTitle>Dashboard</span>
            </a>
            <a mat-list-item routerLink="/chat" routerLinkActive="active">
              <mat-icon matListItemIcon>chat</mat-icon>
              <span matListItemTitle>AI Chat</span>
            </a>
            <a mat-list-item routerLink="/playbooks" routerLinkActive="active">
              <mat-icon matListItemIcon>description</mat-icon>
              <span matListItemTitle>Playbooks</span>
            </a>
            <a mat-list-item routerLink="/executions" routerLinkActive="active">
              <mat-icon matListItemIcon>play_circle</mat-icon>
              <span matListItemTitle>Executions</span>
            </a>
            <a mat-list-item routerLink="/servers" routerLinkActive="active">
              <mat-icon matListItemIcon>dns</mat-icon>
              <span matListItemTitle>Servers</span>
            </a>
            <a mat-list-item routerLink="/workflows" routerLinkActive="active">
              <mat-icon matListItemIcon>account_tree</mat-icon>
              <span matListItemTitle>Workflows</span>
            </a>
            <a mat-list-item routerLink="/help" routerLinkActive="active">
              <mat-icon matListItemIcon>help</mat-icon>
              <span matListItemTitle>Help</span>
            </a>
          </mat-nav-list>
        </mat-drawer>

        <mat-drawer-content class="app-main-content">
          <router-outlet></router-outlet>
        </mat-drawer-content>
      </mat-drawer-container>
    </div>
  `,
  styles: [`
    .app-container {
      display: flex;
      flex-direction: column;
      height: 100vh;
    }

    .app-toolbar {
      z-index: 2;
    }

    .app-title {
      font-size: 20px;
      font-weight: 500;
    }

    .spacer {
      flex: 1 1 auto;
    }

    .app-sidenav-container {
      flex: 1;
    }

    .app-sidenav {
      width: 250px;
      padding: 16px;
    }

    .app-main-content {
      padding: 20px;
    }

    .active {
      background-color: rgba(0, 0, 0, 0.04);
    }
  `]
})
export class AppComponent {
  title = 'AIMP';

  @ViewChild('drawer') drawer!: MatDrawer;

  constructor(private authService: AuthService) {}

  isAuthenticated(): boolean {
    return this.authService.isAuthenticated();
  }

  logout(): void {
    this.authService.logout();
  }
}
