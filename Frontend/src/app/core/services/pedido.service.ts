import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Pedido } from '../interfaces/models';

@Injectable({ providedIn: 'root' })
export class PedidoService {
  private http = inject(HttpClient);
  private base = `${environment.apiUrl}/api/pedidos`;

  getMisPedidos(usuarioId: number) {
    return this.http.get<Pedido[]>(`${this.base}/usuario/${usuarioId}`);
  }

  getAll() {
    return this.http.get<Pedido[]>(this.base);
  }

  crear(body: {
    usuario: { id: number };
    detalles: { producto: { id: number }; cantidad: number }[];
    direccionEnvio: string;
    metodoPago: string;
  }) {
    return this.http.post<Pedido>(this.base, body);
  }

  cambiarEstado(id: number, estado: Pedido['estado']) {
    return this.http.put<Pedido>(`${this.base}/${id}/estado`, { estado });
  }
}
