import { Injectable, signal, computed, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { tap } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { AuthResponse, LoginRequest, RegisterRequest } from '../interfaces/models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private readonly STORAGE_KEY = 'auth';

  currentUser = signal<AuthResponse | null>(null);
  isLoggedIn  = computed(() => this.currentUser() !== null);
  isAdmin     = computed(() =>
    ['ROLE_ADMIN', 'ROLE_VENDEDOR'].includes(this.currentUser()?.rol ?? '')
  );

  login(req: LoginRequest) {
    return this.http
      .post<AuthResponse>(`${environment.apiUrl}/api/auth/login`, req)
      .pipe(tap(res => this.persist(res)));
  }

  register(req: RegisterRequest) {
    return this.http
      .post<AuthResponse>(`${environment.apiUrl}/api/auth/register`, req)
      .pipe(tap(res => this.persist(res)));
  }

  loginWithOAuthToken(token: string) {
    const payload = this.decodeJwt(token);
    const email = payload?.sub ?? '';
    const user: AuthResponse = {
      id:     payload?.id     ?? 0,
      token,
      email,
      nombre: payload?.nombre ?? (email.split('@')[0] || 'Usuario'),
      rol:    payload?.rol    ?? 'ROLE_CLIENTE',
    };

    this.persist(user);
  }

  logout() {
    localStorage.removeItem(this.STORAGE_KEY);
    this.currentUser.set(null);
  }

  loadFromStorage() {
    const raw = localStorage.getItem(this.STORAGE_KEY);
    if (raw) {
      try {
        this.currentUser.set(JSON.parse(raw) as AuthResponse);
      } catch {
        localStorage.removeItem(this.STORAGE_KEY);
      }
    }
  }

  private persist(res: AuthResponse) {
    localStorage.setItem(this.STORAGE_KEY, JSON.stringify(res));
    this.currentUser.set(res);
  }

  private decodeJwt(token: string): { sub?: string; id?: number; nombre?: string; rol?: string } | null {
    try {
      const payload = token.split('.')[1];
      const normalized = payload.replace(/-/g, '+').replace(/_/g, '/');
      return JSON.parse(atob(normalized));
    } catch {
      return null;
    }
  }
}
