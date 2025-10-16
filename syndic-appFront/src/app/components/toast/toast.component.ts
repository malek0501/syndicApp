import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';

export interface ToastMessage {
  type: 'success' | 'error' | 'warning' | 'info';
  title: string;
  message: string;
  duration?: number;
}

@Component({
  selector: 'app-toast',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="toast-container" *ngIf="show">
      <div class="toast" [ngClass]="'toast-' + toast.type">
        <div class="toast-header">
          <i class="toast-icon" [ngClass]="getIcon()"></i>
          <strong class="toast-title">{{ toast.title }}</strong>
          <button type="button" class="btn-close" (click)="close()"></button>
        </div>
        <div class="toast-body" *ngIf="toast.message">
          {{ toast.message }}
        </div>
      </div>
    </div>
  `,
  styles: [`
    .toast-container {
      position: fixed;
      top: 20px;
      right: 20px;
      z-index: 1060;
      animation: slideInRight 0.3s ease;
    }
    
    @keyframes slideInRight {
      from {
        transform: translateX(100%);
        opacity: 0;
      }
      to {
        transform: translateX(0);
        opacity: 1;
      }
    }
    
    .toast {
      background: white;
      border-radius: 12px;
      box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
      border: none;
      min-width: 300px;
      max-width: 400px;
      overflow: hidden;
    }
    
    .toast-header {
      display: flex;
      align-items: center;
      padding: 1rem;
      border-bottom: 1px solid rgba(0, 0, 0, 0.1);
      background: rgba(0, 0, 0, 0.02);
    }
    
    .toast-icon {
      font-size: 1.2rem;
      margin-right: 0.75rem;
    }
    
    .toast-title {
      flex: 1;
      font-weight: 600;
      font-size: 0.95rem;
    }
    
    .toast-body {
      padding: 1rem;
      color: #6c757d;
    }
    
    .btn-close {
      background: none;
      border: none;
      font-size: 1.2rem;
      cursor: pointer;
      opacity: 0.6;
      transition: opacity 0.2s;
    }
    
    .btn-close:hover {
      opacity: 1;
    }
    
    .btn-close::before {
      content: '×';
    }
    
    .toast-success .toast-icon {
      color: #28a745;
    }
    
    .toast-error .toast-icon {
      color: #dc3545;
    }
    
    .toast-warning .toast-icon {
      color: #ffc107;
    }
    
    .toast-info .toast-icon {
      color: #17a2b8;
    }
    
    .toast-success {
      border-left: 4px solid #28a745;
    }
    
    .toast-error {
      border-left: 4px solid #dc3545;
    }
    
    .toast-warning {
      border-left: 4px solid #ffc107;
    }
    
    .toast-info {
      border-left: 4px solid #17a2b8;
    }
  `]
})
export class ToastComponent {
  @Input() toast: ToastMessage = { type: 'info', title: '', message: '' };
  @Input() show: boolean = false;
  @Output() onClose = new EventEmitter<void>();

  ngOnInit() {
    if (this.toast.duration && this.toast.duration > 0) {
      setTimeout(() => {
        this.close();
      }, this.toast.duration);
    }
  }

  close() {
    this.show = false;
    this.onClose.emit();
  }

  getIcon(): string {
    switch (this.toast.type) {
      case 'success':
        return 'cil-check-circle';
      case 'error':
        return 'cil-warning';
      case 'warning':
        return 'cil-exclamation-triangle';
      case 'info':
        return 'cil-info';
      default:
        return 'cil-info';
    }
  }
}