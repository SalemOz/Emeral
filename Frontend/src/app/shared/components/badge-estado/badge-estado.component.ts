import { Component, Input } from '@angular/core';
import { NgClass } from '@angular/common';

type EstadoPedido = 'PENDIENTE' | 'PAGADO' | 'ENVIADO' | 'ENTREGADO' | 'CANCELADO';

@Component({
  selector: 'app-badge-estado',
  standalone: true,
  imports: [NgClass],
  template: `
    <span class="px-2.5 py-0.5 rounded-full text-xs font-semibold" [ngClass]="clases[estado]">
      {{ estado }}
    </span>
  `,
})
export class BadgeEstadoComponent {
  @Input() estado!: EstadoPedido;

  clases: Record<EstadoPedido, string> = {
    PENDIENTE:  'bg-yellow-100 text-yellow-800',
    PAGADO:     'bg-blue-100 text-blue-800',
    ENVIADO:    'bg-cyan-100 text-cyan-800',
    ENTREGADO:  'bg-green-100 text-green-800',
    CANCELADO:  'bg-red-100 text-red-800',
  };
}
