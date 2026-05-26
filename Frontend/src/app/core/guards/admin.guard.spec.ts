import { TestBed } from '@angular/core/testing';
import { UrlTree } from '@angular/router';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { adminGuard } from './admin.guard';
import { AuthService } from '../services/auth.service';

describe('adminGuard', () => {
  let authService: AuthService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    authService = TestBed.inject(AuthService);
  });

  it('should return true when user has ROLE_ADMIN', () => {
    authService.currentUser.set({
      id: 1, token: 'tok', email: 'admin@test.com', nombre: 'Admin', rol: 'ROLE_ADMIN',
    });
    const result = TestBed.runInInjectionContext(() =>
      adminGuard({} as any, {} as any)
    );
    expect(result).toBeTrue();
  });

  it('should return true when user has ROLE_VENDEDOR', () => {
    authService.currentUser.set({
      id: 2, token: 'tok', email: 'vendor@test.com', nombre: 'Vendedor', rol: 'ROLE_VENDEDOR',
    });
    const result = TestBed.runInInjectionContext(() =>
      adminGuard({} as any, {} as any)
    );
    expect(result).toBeTrue();
  });

  it('should redirect to / when user is a CLIENTE', () => {
    authService.currentUser.set({
      id: 3, token: 'tok', email: 'cliente@test.com', nombre: 'Cliente', rol: 'ROLE_CLIENTE',
    });
    const result = TestBed.runInInjectionContext(() =>
      adminGuard({} as any, {} as any)
    );
    expect(result).toBeInstanceOf(UrlTree);
    expect((result as UrlTree).toString()).toBe('/');
  });

  it('should redirect to / when no user is logged in', () => {
    authService.currentUser.set(null);
    const result = TestBed.runInInjectionContext(() =>
      adminGuard({} as any, {} as any)
    );
    expect(result).toBeInstanceOf(UrlTree);
  });
});
