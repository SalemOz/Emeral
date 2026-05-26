import { Component, inject } from '@angular/core';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-toast',
  standalone: true,
  template: `
    <div class="fixed top-5 right-5 z-50 flex flex-col gap-2 pointer-events-none">
      @for (toast of svc.toasts(); track toast.id) {
        <div class="flex items-center gap-2.5 bg-gray-900 text-white pl-3.5 pr-2 py-2.5
                    rounded-full text-sm font-medium shadow-lg pointer-events-auto toast-enter">
          <span class="w-2 h-2 rounded-full flex-shrink-0"
                [class]="toast.type === 'success' ? 'bg-emerald-400'
                        : toast.type === 'error'   ? 'bg-red-400'
                        : 'bg-blue-400'">
          </span>
          <span>{{ toast.message }}</span>
          <button (click)="svc.dismiss(toast.id)"
                  class="ml-0.5 opacity-50 hover:opacity-100 transition-opacity w-5 h-5
                         flex items-center justify-center rounded-full hover:bg-white/10 text-xs">
            ✕
          </button>
        </div>
      }
    </div>
  `,
})
export class ToastComponent {
  svc = inject(ToastService);
}
