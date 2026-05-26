import { Component, inject, signal } from '@angular/core';
import { finalize } from 'rxjs';
import { ReporteService } from '../../../core/services/reporte.service';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-reportes-admin',
  standalone: true,
  imports: [],
  templateUrl: './reportes-admin.page.html',
})
export class ReportesAdminPage {
  private reporteService = inject(ReporteService);
  private toast = inject(ToastService);

  cargandoVentas = signal(false);
  cargandoStock = signal(false);

  /** Descarga el reporte de ventas como PDF. */
  descargarVentas(): void {
    this.cargandoVentas.set(true);
    this.reporteService
      .descargarVentas()
      .pipe(finalize(() => this.cargandoVentas.set(false)))
      .subscribe({
        next: (blob) => this.triggerDescarga(blob, 'reporte-ventas.pdf'),
        error: () => this.toast.show('Error al descargar el reporte de ventas', 'error'),
      });
  }

  /** Descarga el reporte de stock como PDF. */
  descargarStock(): void {
    this.cargandoStock.set(true);
    this.reporteService
      .descargarStock()
      .pipe(finalize(() => this.cargandoStock.set(false)))
      .subscribe({
        next: (blob) => this.triggerDescarga(blob, 'reporte-stock.pdf'),
        error: () => this.toast.show('Error al descargar el reporte de stock', 'error'),
      });
  }

  /** Crea un enlace temporal para forzar la descarga del Blob como archivo. */
  private triggerDescarga(blob: Blob, nombreArchivo: string): void {
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = nombreArchivo;
    a.click();
    URL.revokeObjectURL(url);
  }
}
