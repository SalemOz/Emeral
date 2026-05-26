import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { AuthService } from './auth.service';
import { environment } from '../../../environments/environment';

describe('AuthService', () => {
  let service: AuthService;
  let http: HttpTestingController;

  const mockResponse = {
    id: 1,
    token: 'test-token',
    email: 'user@test.com',
    nombre: 'Test User',
    rol: 'ROLE_CLIENTE',
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    service = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
    localStorage.clear();
  });

  afterEach(() => http.verify());

  it('login should update currentUser signal and persist token', () => {
    service.login({ email: 'user@test.com', password: '123456' }).subscribe();
    const req = http.expectOne(`${environment.apiUrl}/api/auth/login`);
    req.flush(mockResponse);
    expect(service.currentUser()).toEqual(mockResponse);
    expect(localStorage.getItem('auth')).toBe(JSON.stringify(mockResponse));
  });

  it('logout should clear currentUser signal and localStorage', () => {
    service.login({ email: 'user@test.com', password: '123456' }).subscribe();
    http.expectOne(`${environment.apiUrl}/api/auth/login`).flush(mockResponse);
    service.logout();
    expect(service.currentUser()).toBeNull();
    expect(localStorage.getItem('auth')).toBeNull();
  });

  it('loadFromStorage should restore session from localStorage', () => {
    localStorage.setItem('auth', JSON.stringify(mockResponse));
    service.loadFromStorage();
    expect(service.currentUser()).toEqual(mockResponse);
  });

  it('isLoggedIn should be true when currentUser is set', () => {
    localStorage.setItem('auth', JSON.stringify(mockResponse));
    service.loadFromStorage();
    expect(service.isLoggedIn()).toBeTrue();
  });
});
