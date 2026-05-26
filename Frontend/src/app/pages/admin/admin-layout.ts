import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-admin-layout',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <div class="flex min-h-screen pt-16">
      <aside class="w-56 bg-primary-dark text-white flex flex-col py-6 px-4 fixed top-16 bottom-0">
        <p class="text-primary-light text-xs font-semibold uppercase tracking-wider mb-4">Administración</p>
        <nav class="flex flex-col gap-1">
          <a routerLink="/admin/dashboard" routerLinkActive="bg-primary/30 text-white"
             class="px-3 py-2 rounded-lg text-sm text-primary-light hover:text-white hover:bg-primary/20 transition-colors">
            📊 Dashboard
          </a>
          <a routerLink="/admin/productos" routerLinkActive="bg-primary/30 text-white"
             class="px-3 py-2 rounded-lg text-sm text-primary-light hover:text-white hover:bg-primary/20 transition-colors">
            🔆 Productos
          </a>
          <a routerLink="/admin/pedidos" routerLinkActive="bg-primary/30 text-white"
             class="px-3 py-2 rounded-lg text-sm text-primary-light hover:text-white hover:bg-primary/20 transition-colors">
            📦 Pedidos
          </a>
          <a routerLink="/admin/usuarios" routerLinkActive="bg-primary/30 text-white"
             class="px-3 py-2 rounded-lg text-sm text-primary-light hover:text-white hover:bg-primary/20 transition-colors">
            👥 Usuarios
          </a>
          <a routerLink="/admin/reportes" routerLinkActive="bg-primary/30 text-white"
             class="px-3 py-2 rounded-lg text-sm text-primary-light hover:text-white hover:bg-primary/20 transition-colors">
            📄 Reportes
          </a>
        </nav>
        <div class="mt-auto">
          <p class="text-xs text-primary-light">{{ auth.currentUser()?.email }}</p>
        </div>
      </aside>
      <main class="ml-56 flex-1 p-8 bg-gray-50">
        <router-outlet></router-outlet>
      </main>
    </div>
  `,
})
export class AdminLayout {
  auth = inject(AuthService);
}
