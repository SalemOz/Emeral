import { Component, Input, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DecimalPipe } from '@angular/common';
import { Producto } from '../../../core/interfaces/models';
import { CarritoService } from '../../../core/services/carrito.service';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-tarjeta-producto',
  standalone: true,
  imports: [RouterLink, DecimalPipe],
  templateUrl: './tarjeta-producto.component.html',
})
export class TarjetaProductoComponent {
  @Input({ required: true }) producto!: Producto;
  carrito = inject(CarritoService);
  private toast = inject(ToastService);

  agregarAlCarrito() {
    this.carrito.agregar(this.producto);
    this.toast.show('Producto agregado al carrito');
  }
}
