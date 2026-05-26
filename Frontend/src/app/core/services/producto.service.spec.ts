import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { ProductoService } from './producto.service';
import { environment } from '../../../environments/environment';

describe('ProductoService', () => {
  let service: ProductoService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ imports: [HttpClientTestingModule] });
    service = TestBed.inject(ProductoService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('getAll should call GET /api/productos with pagination params', () => {
    service.getAll(0, 9).subscribe();
    const req = http.expectOne(`${environment.apiUrl}/api/productos?page=0&size=9`);
    expect(req.request.method).toBe('GET');
    req.flush({ content: [], totalPages: 0, totalElements: 0, number: 0, size: 9 });
  });

  it('buscar should call GET /api/productos/buscar', () => {
    service.buscar('panel').subscribe();
    const req = http.expectOne(`${environment.apiUrl}/api/productos/buscar?q=panel`);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });
});
