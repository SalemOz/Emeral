import { TranslateModule } from '@ngx-translate/core';
import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ProductoService } from '../../core/services/producto.service';
import { Producto } from '../../core/interfaces/models';
import { TarjetaProductoComponent } from '../../shared/components/tarjeta-producto/tarjeta-producto.component';
import { SpinnerComponent } from '../../shared/components/spinner/spinner.component';

@Component({
  selector: 'app-home-page',
  standalone: true,
  imports: [TranslateModule, RouterLink, TarjetaProductoComponent, SpinnerComponent],
  templateUrl: './home.page.html',
})
export class HomePage implements OnInit {
  private productoService = inject(ProductoService);

  destacados = signal<Producto[]>([]);
  loading    = signal(true);

  ngOnInit() {
    this.productoService.getAll(0, 6).subscribe({
      next: res => { this.destacados.set(res.content); this.loading.set(false); },
      error: () => this.loading.set(false),
    });
  }
}
