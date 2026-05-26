import { TranslateModule } from '@ngx-translate/core';
import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { CurrencyPipe } from '@angular/common';
import { CarritoService } from '../../core/services/carrito.service';
import { PedidoService } from '../../core/services/pedido.service';
import { AuthService } from '../../core/services/auth.service';
import { ToastService } from '../../core/services/toast.service';
import { Pedido } from '../../core/interfaces/models';

@Component({
  selector: 'app-checkout',
  standalone: true,
  imports: [TranslateModule, ReactiveFormsModule, CurrencyPipe, RouterLink],
  templateUrl: './checkout.page.html',
})
export class CheckoutPage {
  carrito  = inject(CarritoService);
  private pedidoService = inject(PedidoService);
  private auth   = inject(AuthService);
  private router = inject(Router);
  private fb     = inject(FormBuilder);
  private toast  = inject(ToastService);

  form = this.fb.group({
    direccionEnvio: ['', Validators.required],
    metodoPago: ['Tarjeta', Validators.required],
  });

  enviando = signal(false);
  error    = signal<string | null>(null);

  confirmar() {
    if (this.form.invalid) return;

    const user = this.auth.currentUser();
    if (!user?.id) {
      this.error.set('Sesión no válida. Por favor inicia sesión nuevamente.');
      return;
    }

    if (this.carrito.items().length === 0) {
      this.router.navigate(['/carrito']);
      return;
    }

    this.enviando.set(true);
    this.error.set(null);

    this.pedidoService.crear({
      usuario: { id: user.id },
      detalles: this.carrito.items().map(i => ({
        producto: { id: i.producto.id },
        cantidad: i.cantidad,
      })),
      direccionEnvio: this.form.value.direccionEnvio!,
      metodoPago:     this.form.value.metodoPago!,
    }).subscribe({
      next: (pedido: Pedido) => {
        this.enviando.set(false);
        this.carrito.vaciar();
        this.router.navigate(['/pedido-confirmado'], { state: { pedido } });
      },
      error: () => {
        this.toast.show('Error al crear el pedido. Intenta nuevamente.', 'error');
        this.error.set('Error al crear el pedido. Intenta nuevamente.');
        this.enviando.set(false);
      },
    });
  }
}
