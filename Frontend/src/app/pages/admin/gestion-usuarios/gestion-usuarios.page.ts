import { TranslateModule } from '@ngx-translate/core';
import { Component, inject, signal, OnInit } from '@angular/core';
import { UsuarioService } from '../../../core/services/usuario.service';
import { AuthService } from '../../../core/services/auth.service';
import { Usuario } from '../../../core/interfaces/models';

@Component({
  selector: 'app-gestion-usuarios',
  standalone: true,
  imports: [TranslateModule],
  templateUrl: './gestion-usuarios.page.html',
})
export class GestionUsuariosPage implements OnInit {
  private usuarioService = inject(UsuarioService);
  private auth = inject(AuthService);

  usuarios = signal<Usuario[]>([]);
  cargando = signal(true);
  error    = signal<string | null>(null);

  ngOnInit() {
    this.cargarUsuarios();
  }

  cargarUsuarios() {
    this.cargando.set(true);
    this.error.set(null);
    this.usuarioService.getAll().subscribe({
      next: (data) => {
        this.usuarios.set(data);
        this.cargando.set(false);
      },
      error: () => {
        this.error.set('Error al cargar los usuarios.');
        this.cargando.set(false);
      },
    });
  }

  desactivar(id: number) {
    if (!confirm('¿Desactivar este usuario? Esta acción no se puede deshacer desde aquí.')) return;
    this.usuarioService.desactivar(id).subscribe({
      next: () => {
        this.usuarios.update(list =>
          list.map(u => u.id === id ? { ...u, activo: false } : u)
        );
      },
      error: () => {
        this.error.set('Error al desactivar el usuario.');
      },
    });
  }

  badgeClase(rol: Usuario['rol']): string {
    const mapa: Record<Usuario['rol'], string> = {
      ROLE_ADMIN:    'bg-red-100 text-red-700',
      ROLE_VENDEDOR: 'bg-blue-100 text-blue-700',
      ROLE_CLIENTE:  'bg-green-100 text-green-700',
    };
    return mapa[rol] ?? 'bg-gray-100 text-gray-700';
  }

  etiquetaRol(rol: Usuario['rol']): string {
    const mapa: Record<Usuario['rol'], string> = {
      ROLE_ADMIN:    'Admin',
      ROLE_VENDEDOR: 'Vendedor',
      ROLE_CLIENTE:  'Cliente',
    };
    return mapa[rol] ?? rol;
  }

  esPropioUsuario(email: string): boolean {
    return this.auth.currentUser()?.email === email;
  }
}
