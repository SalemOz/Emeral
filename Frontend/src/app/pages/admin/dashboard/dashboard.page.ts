import { TranslateModule } from '@ngx-translate/core';
import { Component, inject, signal, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ProductoService } from '../../../core/services/producto.service';
import { PedidoService } from '../../../core/services/pedido.service';

@Component({
  selector: 'app-dashboard-page',
  standalone: true,
  imports: [TranslateModule, RouterLink],
  templateUrl: './dashboard.page.html',
})
export class DashboardPage implements OnInit {
  private productoService = inject(ProductoService);
  private pedidoService   = inject(PedidoService);

  totalProductos    = signal(0);
  pedidosPendientes = signal(0);
  pedidosEntregados = signal(0);

  ngOnInit() {
    this.productoService.getAll(0, 1).subscribe(res => this.totalProductos.set(res.totalElements));
    this.pedidoService.getAll().subscribe(pedidos => {
      this.pedidosPendientes.set(pedidos.filter(p => p.estado === 'PENDIENTE').length);
      this.pedidosEntregados.set(pedidos.filter(p => p.estado === 'ENTREGADO').length);
    });
  }
}
