import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { CotizacionService } from './cotizacion.service';
import { environment } from '../../../environments/environment';

describe('CotizacionService', () => {
  let service: CotizacionService;
  let http: HttpTestingController;

  const mockCotizacion = {
    id: 1,
    consumoKwh: 300,
    panelesRecomendados: 5,
    costoEstimado: 5000,
  };

  beforeEach(() => {
    TestBed.configureTestingModule({ imports: [HttpClientTestingModule] });
    service = TestBed.inject(CotizacionService);
    http    = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('calcular should POST to /api/cotizaciones with the request body', () => {
    const req = { consumoKwh: 300 };
    service.calcular(req).subscribe(res => expect(res).toEqual(mockCotizacion));

    const httpReq = http.expectOne(`${environment.apiUrl}/api/cotizaciones`);
    expect(httpReq.request.method).toBe('POST');
    expect(httpReq.request.body).toEqual(req);
    httpReq.flush(mockCotizacion);
  });

  it('getById should GET /api/cotizaciones/:id', () => {
    service.getById(1).subscribe(res => expect(res).toEqual(mockCotizacion));

    const httpReq = http.expectOne(`${environment.apiUrl}/api/cotizaciones/1`);
    expect(httpReq.request.method).toBe('GET');
    httpReq.flush(mockCotizacion);
  });
});
