import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Producto, PageResponse } from '../interfaces/models';

@Injectable({ providedIn: 'root' })
export class ProductoService {
  private http = inject(HttpClient);
  private base = `${environment.apiUrl}/api/productos`;

  getAll(page = 0, size = 9) {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<Producto>>(this.base, { params });
  }

  getById(id: number) {
    return this.http.get<Producto>(`${this.base}/${id}`);
  }

  buscar(q: string) {
    const params = new HttpParams().set('q', q);
    return this.http.get<Producto[]>(`${this.base}/buscar`, { params });
  }

  crear(producto: Partial<Producto>) {
    return this.http.post<Producto>(this.base, producto);
  }

  editar(id: number, producto: Partial<Producto>) {
    return this.http.put<Producto>(`${this.base}/${id}`, producto);
  }

  eliminar(id: number) {
    return this.http.delete<void>(`${this.base}/${id}`);
  }
}
