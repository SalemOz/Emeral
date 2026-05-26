import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { PedidoService } from './pedido.service';
import { environment } from '../../../environments/environment';

describe('PedidoService', () => {
  let service: PedidoService;
  let http: HttpTestingController;

  const mockPedido = {
    id: 1,
    usuario: { id: 1, nombre: 'Test User', email: 'test@test.com' },
    estado: 'PENDIENTE' as const,
    total: 500,
    direccionEnvio: 'Calle 123, Neiva',
    metodoPago: 'Tarjeta',
    detalles: [],
    createdAt: '2026-01-01T00:00:00',
  };

  beforeEach(() => {
    TestBed.configureTestingModule({ imports: [HttpClientTestingModule] });
    service = TestBed.inject(PedidoService);
    http    = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('getMisPedidos should GET /api/pedidos/usuario/:id', () => {
    service.getMisPedidos(1).subscribe(res => expect(res).toEqual([mockPedido]));

    const req = http.expectOne(`${environment.apiUrl}/api/pedidos/usuario/1`);
    expect(req.request.method).toBe('GET');
    req.flush([mockPedido]);
  });

  it('getAll should GET /api/pedidos', () => {
    service.getAll().subscribe(res => expect(res).toEqual([mockPedido]));

    const req = http.expectOne(`${environment.apiUrl}/api/pedidos`);
    expect(req.request.method).toBe('GET');
    req.flush([mockPedido]);
  });

  it('crear should POST /api/pedidos with full body', () => {
    const body = {
      usuario: { id: 1 },
      detalles: [{ producto: { id: 10 }, cantidad: 2 }],
      direccionEnvio: 'Calle 123, Neiva',
      metodoPago: 'Tarjeta',
    };
    service.crear(body).subscribe(res => expect(res).toEqual(mockPedido));

    const req = http.expectOne(`${environment.apiUrl}/api/pedidos`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(body);
    req.flush(mockPedido);
  });

  it('cambiarEstado should PUT /api/pedidos/:id/estado', () => {
    service.cambiarEstado(1, 'PAGADO').subscribe(res => expect(res).toEqual(mockPedido));

    const req = http.expectOne(`${environment.apiUrl}/api/pedidos/1/estado`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual({ estado: 'PAGADO' });
    req.flush(mockPedido);
  });
});
