import { Component } from '@angular/core';

@Component({
  selector: 'app-skeleton-productos',
  standalone: true,
  template: `
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
      @for (_ of skeletons; track $index) {
        <div class="bg-white rounded-2xl border border-gray-100 overflow-hidden">
          <div class="h-48 skeleton"></div>
          <div class="p-4 space-y-3">
            <div class="h-4 skeleton rounded"></div>
            <div class="h-3 skeleton rounded w-2/3"></div>
            <div class="h-5 skeleton rounded w-1/3 mt-1"></div>
            <div class="h-9 skeleton rounded-lg mt-2"></div>
          </div>
        </div>
      }
    </div>
  `,
})
export class SkeletonProductosComponent {
  readonly skeletons = Array.from({ length: 6 });
}
