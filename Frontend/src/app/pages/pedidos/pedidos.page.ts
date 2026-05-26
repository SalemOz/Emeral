import { TranslateModule } from '@ngx-translate/core';
import { Component, inject, signal, OnInit } from '@angular/core';
import { CurrencyPipe, DatePipe, DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { PedidoService } from '../../core/services/pedido.service';
import { AuthService } from '../../core/services/auth.service';
import { Pedido } from '../../core/interfaces/models';
import { BadgeEstadoComponent } from '../../shared/components/badge-estado/badge-estado.component';
import { SpinnerComponent } from '../../shared/components/spinner/spinner.component';

@Component({
  selector: 'app-pedidos-page',
  standalone: true,
  imports: [TranslateModule, CurrencyPipe, DatePipe, DecimalPipe, RouterLink, BadgeEstadoComponent, SpinnerComponent],
  templateUrl: './pedidos.page.html',
})
export class PedidosPage implements OnInit {
  private service = inject(PedidoService);
  private auth    = inject(AuthService);

  pedidos   = signal<Pedido[]>([]);
  loading   = signal(true);
  expandido = signal<number | null>(null);

  ngOnInit() {
    const user = this.auth.currentUser();
    const userId = user?.id;
    if (!userId) {
      this.loading.set(false);
      return;
    }
    this.service.getMisPedidos(userId).subscribe({
      next: p => { this.pedidos.set(p); this.loading.set(false); },
      error: () => this.loading.set(false),
    });
  }

  toggle(id: number) {
    this.expandido.update(v => v === id ? null : id);
  }
}
