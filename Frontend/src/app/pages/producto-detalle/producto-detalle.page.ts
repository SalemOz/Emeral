import { TranslateModule } from '@ngx-translate/core';
import { Component, inject, signal, OnInit, Input } from '@angular/core';
import { CurrencyPipe, DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ProductoService } from '../../core/services/producto.service';
import { CarritoService } from '../../core/services/carrito.service';
import { ToastService } from '../../core/services/toast.service';
import { Producto } from '../../core/interfaces/models';
import { SpinnerComponent } from '../../shared/components/spinner/spinner.component';

@Component({
  selector: 'app-producto-detalle-page',
  standalone: true,
  imports: [TranslateModule, CurrencyPipe, DecimalPipe, RouterLink, SpinnerComponent],
  templateUrl: './producto-detalle.page.html',
})
export class ProductoDetallePage implements OnInit {
  @Input() id!: string;

  private service = inject(ProductoService);
  carrito = inject(CarritoService);
  private toast = inject(ToastService);

  producto = signal<Producto | null>(null);
  loading  = signal(true);
  agregado = signal(false);

  ngOnInit() {
    this.service.getById(+this.id).subscribe({
      next: p => { this.producto.set(p); this.loading.set(false); },
      error: () => this.loading.set(false),
    });
  }

  agregar() {
    if (this.producto()) {
      this.carrito.agregar(this.producto()!);
      this.toast.show('Producto agregado al carrito');
      this.agregado.set(true);
      setTimeout(() => this.agregado.set(false), 2000);
    }
  }
}
