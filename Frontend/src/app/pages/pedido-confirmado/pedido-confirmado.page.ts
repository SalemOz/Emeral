import { Component, inject, signal, OnInit } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { CurrencyPipe } from '@angular/common';
import { TranslateModule } from '@ngx-translate/core';
import { Pedido } from '../../core/interfaces/models';
import { BadgeEstadoComponent } from '../../shared/components/badge-estado/badge-estado.component';

@Component({
  selector: 'app-pedido-confirmado',
  standalone: true,
  imports: [RouterLink, CurrencyPipe, TranslateModule, BadgeEstadoComponent],
  templateUrl: './pedido-confirmado.page.html',
})
export class PedidoConfirmadoPage implements OnInit {
  private router = inject(Router);
  pedido = signal<Pedido | null>(null);

  ngOnInit() {
    const pedido = (history.state as { pedido?: Pedido }).pedido;
    if (!pedido) {
      this.router.navigate(['/pedidos']);
      return;
    }
    this.pedido.set(pedido);
  }
}
