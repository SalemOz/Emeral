import { TranslateModule } from '@ngx-translate/core';
import { Component, inject, signal, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ProductoService } from '../../core/services/producto.service';
import { Producto } from '../../core/interfaces/models';
import { TarjetaProductoComponent } from '../../shared/components/tarjeta-producto/tarjeta-producto.component';
import { SkeletonProductosComponent } from '../../shared/components/skeleton-productos/skeleton-productos.component';
import { debounceTime, distinctUntilChanged, Subject } from 'rxjs';

@Component({
  selector: 'app-productos-page',
  standalone: true,
  imports: [TranslateModule, FormsModule, TarjetaProductoComponent, SkeletonProductosComponent],
  templateUrl: './productos.page.html',
})
export class ProductosPage implements OnInit {
  private service = inject(ProductoService);
  private search$ = new Subject<string>();

  productos  = signal<Producto[]>([]);
  loading    = signal(true);
  query      = signal('');
  page       = signal(0);
  totalPages = signal(0);

  ngOnInit() {
    this.cargar(0);
    this.search$.pipe(debounceTime(400), distinctUntilChanged()).subscribe(q => {
      if (q.trim()) {
        this.loading.set(true);
        this.service.buscar(q).subscribe(res => {
          this.productos.set(res);
          this.loading.set(false);
          this.totalPages.set(1);
        });
      } else {
        this.cargar(0);
      }
    });
  }

  onSearch(q: string) {
    this.query.set(q);
    this.search$.next(q);
  }

  cargar(p: number) {
    this.loading.set(true);
    this.page.set(p);
    this.service.getAll(p, 9).subscribe(res => {
      this.productos.set(res.content);
      this.totalPages.set(res.totalPages);
      this.loading.set(false);
    });
  }

  pages() {
    return Array.from({ length: this.totalPages() }, (_, i) => i);
  }
}
