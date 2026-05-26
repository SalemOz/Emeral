import { TranslateModule } from '@ngx-translate/core';
import { Component, inject, signal, OnInit } from '@angular/core';
import { CurrencyPipe, DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { PedidoService } from '../../../core/services/pedido.service';
import { Pedido } from '../../../core/interfaces/models';
import { BadgeEstadoComponent } from '../../../shared/components/badge-estado/badge-estado.component';
import { SpinnerComponent } from '../../../shared/components/spinner/spinner.component';

type EstadoPedido = Pedido['estado'];

@Component({
  selector: 'app-pedidos-admin-page',
  standalone: true,
  imports: [TranslateModule, CurrencyPipe, DatePipe, DecimalPipe, FormsModule, BadgeEstadoComponent, SpinnerComponent],
  templateUrl: './pedidos-admin.page.html',
})
export class PedidosAdminPage implements OnInit {
  private service = inject(PedidoService);

  todos   = signal<Pedido[]>([]);
  loading = signal(true);
  filtro  = signal<EstadoPedido | 'TODOS'>('TODOS');

  estados: (EstadoPedido | 'TODOS')[] = ['TODOS', 'PENDIENTE', 'PAGADO', 'ENVIADO', 'ENTREGADO', 'CANCELADO'];

  filtrados() {
    const f = this.filtro();
    return f === 'TODOS' ? this.todos() : this.todos().filter(p => p.estado === f);
  }

  ngOnInit() {
    this.service.getAll().subscribe({
      next: p => { this.todos.set(p); this.loading.set(false); },
      error: () => this.loading.set(false),
    });
  }

  cambiarEstado(pedido: Pedido, estado: EstadoPedido) {
    this.service.cambiarEstado(pedido.id, estado).subscribe(updated => {
      this.todos.update(list => list.map(p => p.id === updated.id ? updated : p));
    });
  }
}
