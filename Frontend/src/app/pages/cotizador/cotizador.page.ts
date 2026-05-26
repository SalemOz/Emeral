import { TranslateModule } from '@ngx-translate/core';
import { Component, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { CurrencyPipe, DecimalPipe } from '@angular/common';
import { CotizacionService } from '../../core/services/cotizacion.service';
import { Cotizacion } from '../../core/interfaces/models';

@Component({
  selector: 'app-cotizador-page',
  standalone: true,
  imports: [TranslateModule, ReactiveFormsModule, CurrencyPipe, DecimalPipe],
  templateUrl: './cotizador.page.html',
})
export class CotizadorPage {
  private fb      = inject(FormBuilder);
  private service = inject(CotizacionService);

  resultado = signal<Cotizacion | null>(null);
  loading   = signal(false);
  error     = signal<string | null>(null);

  form = this.fb.group({
    consumoMensualKwh: [null as number | null, [Validators.required, Validators.min(1), Validators.max(10000)]],
  });

  calcular() {
    if (this.form.invalid) return;
    this.loading.set(true);
    this.error.set(null);
    this.resultado.set(null);
    this.service.calcular({ consumoKwh: this.form.value.consumoMensualKwh! }).subscribe({
      next: res => { this.resultado.set(res); this.loading.set(false); },
      error: () => { this.error.set('Error al calcular. Intenta nuevamente.'); this.loading.set(false); },
    });
  }
}
