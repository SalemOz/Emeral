import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Cotizacion, CotizacionRequest } from '../interfaces/models';

@Injectable({ providedIn: 'root' })
export class CotizacionService {
  private http = inject(HttpClient);
  private base = `${environment.apiUrl}/api/cotizaciones`;

  calcular(req: CotizacionRequest) {
    return this.http.post<Cotizacion>(this.base, req);
  }

  getById(id: number) {
    return this.http.get<Cotizacion>(`${this.base}/${id}`);
  }
}
