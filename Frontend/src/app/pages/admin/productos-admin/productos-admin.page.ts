import { TranslateModule } from '@ngx-translate/core';
import { Component, inject, signal, OnInit } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { ProductoService } from '../../../core/services/producto.service';
import { Producto } from '../../../core/interfaces/models';
import { SpinnerComponent } from '../../../shared/components/spinner/spinner.component';

@Component({
  selector: 'app-productos-admin-page',
  standalone: true,
  imports: [TranslateModule, DecimalPipe, ReactiveFormsModule, SpinnerComponent],
  templateUrl: './productos-admin.page.html',
})
export class ProductosAdminPage implements OnInit {
  private service = inject(ProductoService);
  private fb      = inject(FormBuilder);

  productos    = signal<Producto[]>([]);
  loading      = signal(true);
  modalAbierto = signal(false);
  editando     = signal<Producto | null>(null);
  guardando    = signal(false);

  form = this.fb.group({
    nombre:        ['', [Validators.required]],
    descripcion:   ['', [Validators.required]],
    precio:        [0, [Validators.required, Validators.min(0)]],
    stock:         [0, [Validators.required, Validators.min(0)]],
    potenciaWatts: [0, [Validators.required, Validators.min(1)]],
    eficiencia:    [0, [Validators.required, Validators.min(1), Validators.max(100)]],
    garantiaAnios: [0, [Validators.required, Validators.min(1)]],
    imagenUrl:     [''],
  });

  ngOnInit() { this.cargar(); }

  cargar() {
    this.loading.set(true);
    this.service.getAll(0, 100).subscribe(res => {
      this.productos.set(res.content);
      this.loading.set(false);
    });
  }

  abrirCrear() {
    this.editando.set(null);
    this.form.reset();
    this.modalAbierto.set(true);
  }

  abrirEditar(p: Producto) {
    this.editando.set(p);
    this.form.patchValue(p);
    this.modalAbierto.set(true);
  }

  cerrar() { this.modalAbierto.set(false); }

  guardar() {
    if (this.form.invalid) return;
    this.guardando.set(true);
    const v = this.form.value;
    const data: Partial<Producto> = {
      nombre:        v.nombre!,
      descripcion:   v.descripcion!,
      precio:        v.precio as any,
      stock:         v.stock!,
      potenciaWatts: v.potenciaWatts!,
      eficiencia:    v.eficiencia as any,
      garantiaAnios: v.garantiaAnios!,
      imagenUrl:     v.imagenUrl ?? undefined,
    };
    const op = this.editando()
      ? this.service.editar(this.editando()!.id, data)
      : this.service.crear(data);
    op.subscribe({
      next: () => { this.cerrar(); this.cargar(); this.guardando.set(false); },
      error: () => this.guardando.set(false),
    });
  }

  eliminar(id: number) {
    if (!confirm('¿Eliminar este producto?')) return;
    this.service.eliminar(id).subscribe(() => this.cargar());
  }
}
