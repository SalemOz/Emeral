import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient, withInterceptors, HttpClient } from '@angular/common/http';
import { jwtInterceptor } from './jwt.interceptor';

describe('jwtInterceptor', () => {
  let http: HttpClient;
  let controller: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([jwtInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpClient);
    controller = TestBed.inject(HttpTestingController);
    localStorage.clear();
  });

  afterEach(() => controller.verify());

  it('should add Authorization header when token exists in localStorage', () => {
    localStorage.setItem('auth', JSON.stringify({ token: 'my-jwt' }));
    http.get('/api/productos').subscribe();
    const req = controller.expectOne('/api/productos');
    expect(req.request.headers.get('Authorization')).toBe('Bearer my-jwt');
    req.flush([]);
  });

  it('should NOT add Authorization header for /api/auth routes', () => {
    localStorage.setItem('auth', JSON.stringify({ token: 'my-jwt' }));
    http.post('/api/auth/login', {}).subscribe();
    const req = controller.expectOne('/api/auth/login');
    expect(req.request.headers.has('Authorization')).toBeFalse();
    req.flush({});
  });

  it('should NOT add Authorization header when no token', () => {
    http.get('/api/productos').subscribe();
    const req = controller.expectOne('/api/productos');
    expect(req.request.headers.has('Authorization')).toBeFalse();
    req.flush([]);
  });
});
