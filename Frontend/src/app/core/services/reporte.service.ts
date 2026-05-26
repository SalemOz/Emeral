import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

/**
 * Servicio para descargar reportes PDF generados por el backend con JasperReports.
 * Los endpoints requieren rol ADMIN — el JWT se adjunta automáticamente por el jwtInterceptor.
 */
@Injectable({ providedIn: 'root' })
export class ReporteService {
  private http = inject(HttpClient);
  private base = environment.apiUrl;

  /**
   * Solicita el reporte de ventas (pedidos PAGADO/ENTREGADO) como Blob PDF.
   */
  descargarVentas(): Observable<Blob> {
    return this.http.get(`${this.base}/api/reportes/ventas/pdf`, {
      responseType: 'blob',
    });
  }

  /**
   * Solicita el reporte de stock (productos activos) como Blob PDF.
   */
  descargarStock(): Observable<Blob> {
    return this.http.get(`${this.base}/api/reportes/stock/pdf`, {
      responseType: 'blob',
    });
  }
}
