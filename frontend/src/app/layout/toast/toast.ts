import { Component, inject } from '@angular/core';
import { ToastService } from '../../services/toast';

@Component({
  selector: 'app-toast',
  standalone: true,
  template: `
    @if (toastService.toast(); as t) {
      <div class="toast" [class]="t.type">
        {{ t.message }}
      </div>
    }
  `,
  styles: [`
    .toast {
      position: fixed;
      top: 24px;
      right: 24px;
      padding: 14px 28px;
      border-radius: var(--radius-sm);
      font-size: 14px;
      font-weight: 500;
      font-family: var(--font-family);
      color: var(--color-text-inverted);
      z-index: 9999;
      animation: slideIn 0.3s ease, fadeOut 0.3s ease 2.7s;
      box-shadow: var(--shadow-hover);
    }
    .success { background: var(--color-success); }
    .error { background: var(--color-danger); }
    @keyframes slideIn {
      from { transform: translateX(100%); opacity: 0; }
      to { transform: translateX(0); opacity: 1; }
    }
    @keyframes fadeOut {
      from { opacity: 1; }
      to { opacity: 0; }
    }
  `]
})
export class Toast {
  toastService = inject(ToastService);
}