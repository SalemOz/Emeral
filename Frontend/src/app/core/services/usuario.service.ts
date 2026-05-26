import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Usuario } from '../interfaces/models';

@Injectable({ providedIn: 'root' })
export class UsuarioService {
  private http = inject(HttpClient);
  private base = `${environment.apiUrl}/api/usuarios`;

  getAll() {
    return this.http.get<Usuario[]>(this.base);
  }

  desactivar(id: number) {
    return this.http.delete<void>(`${this.base}/${id}`);
  }
}
