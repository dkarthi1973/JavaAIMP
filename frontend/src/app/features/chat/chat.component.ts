import { Component, OnInit, OnDestroy, ViewChild, ElementRef, AfterViewChecked } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatChipsModule } from '@angular/material/chips';
import { MatTooltipModule } from '@angular/material/tooltip';
import { ApiService } from '../../core/services/api.service';

function uuidv4(): string {
  return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, function(c) {
    const r = Math.random() * 16 | 0, v = c == 'x' ? r : (r & 0x3 | 0x8);
    return v.toString(16);
  });
}

interface ChatMessage {
  id: string;
  role: 'user' | 'assistant';
  content: string;
  timestamp: Date;
  agentType?: string;
}

interface SuggestedPrompt {
  text: string;
  icon: string;
}

@Component({
  selector: 'app-chat',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatChipsModule,
    MatTooltipModule
  ],
  template: `
    <div class="chat-container">
      <mat-card class="chat-card">
        <mat-card-header class="chat-header">
          <mat-card-title>
            <div class="header-content">
              <mat-icon class="ai-icon">smart_toy</mat-icon>
              <h1>AI Assistant</h1>
            </div>
          </mat-card-title>
          <mat-card-subtitle>
            Ask me anything about your infrastructure, playbooks, or automation tasks
          </mat-card-subtitle>
        </mat-card-header>

        <mat-card-content class="chat-content">
          <!-- Welcome Screen -->
          <div *ngIf="messages.length === 0" class="welcome-screen">
            <div class="welcome-icon">
              <mat-icon>smart_toy</mat-icon>
            </div>
            <h2>How can I help you today?</h2>
            <p>I can help you with infrastructure management, playbook generation, and more.</p>

            <div class="suggested-prompts">
              <button
                mat-stroked-button
                *ngFor="let prompt of suggestedPrompts"
                (click)="useSuggestedPrompt(prompt.text)"
                class="prompt-button"
              >
                <mat-icon>{{ prompt.icon }}</mat-icon>
                {{ prompt.text }}
              </button>
            </div>
          </div>

          <!-- Chat Messages -->
          <div *ngIf="messages.length > 0" class="messages-container" #messagesContainer>
            <div
              *ngFor="let message of messages"
              class="message"
              [class.user-message]="message.role === 'user'"
              [class.assistant-message]="message.role === 'assistant'"
            >
              <div class="message-avatar">
                <mat-icon *ngIf="message.role === 'user'">person</mat-icon>
                <mat-icon *ngIf="message.role === 'assistant'">smart_toy</mat-icon>
              </div>
              <div class="message-content">
                <div class="message-header">
                  <span class="message-role">
                    {{ message.role === 'user' ? 'You' : 'AI Assistant' }}
                  </span>
                  <span class="message-time">
                    {{ message.timestamp | date:'short' }}
                  </span>
                </div>
                <div class="message-text" [innerHTML]="formatMessage(message.content)"></div>
                <mat-chip *ngIf="message.agentType" class="agent-chip">
                  {{ message.agentType }}
                </mat-chip>
              </div>
            </div>

            <!-- Loading Indicator -->
            <div *ngIf="loading" class="message assistant-message">
              <div class="message-avatar">
                <mat-icon>smart_toy</mat-icon>
              </div>
              <div class="message-content">
                <div class="typing-indicator">
                  <span></span>
                  <span></span>
                  <span></span>
                </div>
              </div>
            </div>
          </div>
        </mat-card-content>

        <!-- Input Area -->
        <mat-card-actions class="chat-input-area">
          <mat-form-field appearance="outline" class="chat-input">
            <textarea
              matInput
              [(ngModel)]="userInput"
              placeholder="Type your message here..."
              rows="3"
              (keydown.enter)="onEnterKey($any($event))"
              [disabled]="loading"
              #messageInput
            ></textarea>
          </mat-form-field>
          <button
            mat-fab
            color="primary"
            (click)="sendMessage()"
            [disabled]="!userInput.trim() || loading"
            matTooltip="Send message"
          >
            <mat-icon>send</mat-icon>
          </button>
        </mat-card-actions>

        <!-- Actions Bar -->
        <div class="actions-bar">
          <button mat-button (click)="clearChat()" [disabled]="messages.length === 0">
            <mat-icon>delete</mat-icon>
            Clear Chat
          </button>
          <button mat-button (click)="newConversation()" [disabled]="messages.length === 0">
            <mat-icon>refresh</mat-icon>
            New Conversation
          </button>
        </div>
      </mat-card>
    </div>
  `,
  styles: [`
    .chat-container {
      height: calc(100vh - 120px);
      padding: 24px;
      display: flex;
      justify-content: center;
    }

    .chat-card {
      width: 100%;
      max-width: 1200px;
      display: flex;
      flex-direction: column;
      height: 100%;
    }

    .chat-header {
      border-bottom: 1px solid rgba(0, 0, 0, 0.12);
      padding: 16px 24px;
    }

    .header-content {
      display: flex;
      align-items: center;
      gap: 12px;
    }

    .ai-icon {
      font-size: 32px;
      width: 32px;
      height: 32px;
      color: #667eea;
    }

    .header-content h1 {
      margin: 0;
      font-size: 24px;
      font-weight: 500;
    }

    .chat-content {
      flex: 1;
      overflow: hidden;
      padding: 0 !important;
    }

    .welcome-screen {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      height: 100%;
      padding: 48px;
      text-align: center;
    }

    .welcome-icon {
      width: 120px;
      height: 120px;
      border-radius: 50%;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 24px;
    }

    .welcome-icon mat-icon {
      font-size: 64px;
      width: 64px;
      height: 64px;
      color: white;
    }

    .welcome-screen h2 {
      margin: 0 0 12px 0;
      font-size: 28px;
      font-weight: 500;
      color: #333;
    }

    .welcome-screen p {
      margin: 0 0 32px 0;
      font-size: 16px;
      color: #666;
    }

    .suggested-prompts {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
      gap: 16px;
      width: 100%;
      max-width: 800px;
    }

    .prompt-button {
      height: 64px;
      text-align: left;
      justify-content: flex-start;
      padding: 16px;
    }

    .prompt-button mat-icon {
      margin-right: 12px;
    }

    .messages-container {
      height: 100%;
      overflow-y: auto;
      padding: 24px;
      scroll-behavior: smooth;
    }

    .message {
      display: flex;
      gap: 12px;
      margin-bottom: 24px;
      animation: fadeIn 0.3s ease-in;
    }

    @keyframes fadeIn {
      from { opacity: 0; transform: translateY(10px); }
      to { opacity: 1; transform: translateY(0); }
    }

    .message-avatar {
      flex-shrink: 0;
      width: 40px;
      height: 40px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      background: #f5f5f5;
    }

    .user-message .message-avatar {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    }

    .user-message .message-avatar mat-icon {
      color: white;
    }

    .assistant-message .message-avatar {
      background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
    }

    .assistant-message .message-avatar mat-icon {
      color: white;
    }

    .message-content {
      flex: 1;
      min-width: 0;
    }

    .message-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 8px;
    }

    .message-role {
      font-weight: 600;
      font-size: 14px;
      color: #333;
    }

    .message-time {
      font-size: 12px;
      color: #999;
    }

    .message-text {
      background: #f5f5f5;
      padding: 12px 16px;
      border-radius: 12px;
      white-space: pre-wrap;
      word-wrap: break-word;
      line-height: 1.6;
    }

    .user-message .message-text {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
    }

    .agent-chip {
      margin-top: 8px;
      font-size: 11px;
      height: 24px;
    }

    .typing-indicator {
      display: flex;
      gap: 4px;
      padding: 12px;
      background: #f5f5f5;
      border-radius: 12px;
      width: fit-content;
    }

    .typing-indicator span {
      width: 8px;
      height: 8px;
      border-radius: 50%;
      background: #999;
      animation: typing 1.4s infinite;
    }

    .typing-indicator span:nth-child(2) {
      animation-delay: 0.2s;
    }

    .typing-indicator span:nth-child(3) {
      animation-delay: 0.4s;
    }

    @keyframes typing {
      0%, 60%, 100% { transform: translateY(0); }
      30% { transform: translateY(-10px); }
    }

    .chat-input-area {
      display: flex;
      gap: 12px;
      padding: 16px 24px;
      border-top: 1px solid rgba(0, 0, 0, 0.12);
      align-items: flex-end;
    }

    .chat-input {
      flex: 1;
    }

    .actions-bar {
      display: flex;
      gap: 8px;
      padding: 8px 24px;
      border-top: 1px solid rgba(0, 0, 0, 0.12);
      justify-content: flex-end;
    }
  `]
})
export class ChatComponent implements OnInit, AfterViewChecked, OnDestroy {
  @ViewChild('messagesContainer') private messagesContainer?: ElementRef;
  @ViewChild('messageInput') private messageInput?: ElementRef;

  messages: ChatMessage[] = [];
  userInput: string = '';
  loading: boolean = false;
  conversationId: string = uuidv4();
  private shouldScrollToBottom = false;

  suggestedPrompts: SuggestedPrompt[] = [
    { text: 'Generate a playbook to deploy an application', icon: 'description' },
    { text: 'Show me all running executions', icon: 'play_circle' },
    { text: 'List all servers and their status', icon: 'dns' },
    { text: 'Help me troubleshoot a failed execution', icon: 'bug_report' }
  ];

  constructor(private apiService: ApiService) {}

  ngOnInit(): void {
    // Load conversation history from localStorage if exists
    const savedMessages = localStorage.getItem(`chat_${this.conversationId}`);
    if (savedMessages) {
      this.messages = JSON.parse(savedMessages);
    }
  }

  ngAfterViewChecked(): void {
    if (this.shouldScrollToBottom) {
      this.scrollToBottom();
      this.shouldScrollToBottom = false;
    }
  }

  ngOnDestroy(): void {
    // Save conversation history
    if (this.messages.length > 0) {
      localStorage.setItem(`chat_${this.conversationId}`, JSON.stringify(this.messages));
    }
  }

  sendMessage(): void {
    if (!this.userInput.trim() || this.loading) {
      return;
    }

    const userMessage: ChatMessage = {
      id: uuidv4(),
      role: 'user',
      content: this.userInput.trim(),
      timestamp: new Date()
    };

    this.messages.push(userMessage);
    const messageText = this.userInput.trim();
    this.userInput = '';
    this.loading = true;
    this.shouldScrollToBottom = true;

    this.apiService.chat(messageText, this.conversationId).subscribe({
      next: (response) => {
        this.loading = false;
        if (response.success && response.data) {
          const assistantMessage: ChatMessage = {
            id: uuidv4(),
            role: 'assistant',
            content: response.data.response || response.data.message || 'I received your message.',
            timestamp: new Date(),
            agentType: response.data.agentType
          };
          this.messages.push(assistantMessage);
          this.shouldScrollToBottom = true;
        }
      },
      error: (error) => {
        this.loading = false;
        const errorMessage: ChatMessage = {
          id: uuidv4(),
          role: 'assistant',
          content: 'Sorry, I encountered an error processing your request. Please try again.',
          timestamp: new Date()
        };
        this.messages.push(errorMessage);
        this.shouldScrollToBottom = true;
        console.error('Chat error:', error);
      }
    });
  }

  onEnterKey(event: KeyboardEvent): void {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault();
      this.sendMessage();
    }
  }

  useSuggestedPrompt(prompt: string): void {
    this.userInput = prompt;
    this.messageInput?.nativeElement.focus();
  }

  clearChat(): void {
    this.messages = [];
    localStorage.removeItem(`chat_${this.conversationId}`);
  }

  newConversation(): void {
    this.clearChat();
    this.conversationId = uuidv4();
  }

  formatMessage(content: string): string {
    // Simple formatting: convert newlines to <br> and apply basic markdown-like formatting
    return content
      .replace(/\n/g, '<br>')
      .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
      .replace(/\*(.*?)\*/g, '<em>$1</em>')
      .replace(/`(.*?)`/g, '<code>$1</code>');
  }

  private scrollToBottom(): void {
    if (this.messagesContainer) {
      const element = this.messagesContainer.nativeElement;
      element.scrollTop = element.scrollHeight;
    }
  }
}
