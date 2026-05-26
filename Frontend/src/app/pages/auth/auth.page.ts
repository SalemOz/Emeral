import { TranslateModule } from '@ngx-translate/core';
import { Component, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-auth-page',
  standalone: true,
  imports: [TranslateModule, ReactiveFormsModule],
  templateUrl: './auth.page.html',
})
export class AuthPage {
  private fb     = inject(FormBuilder);
  private auth   = inject(AuthService);
  private router = inject(Router);

  tab     = signal<'login' | 'registro'>('login');
  error   = signal<string | null>(null);
  loading = signal(false);

  loginForm = this.fb.group({
    email:    ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]],
  });

  registroForm = this.fb.group({
    nombre:   ['', [Validators.required, Validators.minLength(2)]],
    apellido: ['', [Validators.required, Validators.minLength(2)]],
    email:    ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]],
  });

  submitLogin() {
    if (this.loginForm.invalid) return;
    this.loading.set(true);
    this.error.set(null);
    this.auth.login({
      email:    this.loginForm.value.email!,
      password: this.loginForm.value.password!,
    }).subscribe({
      next: res => {
        this.loading.set(false);
        this.router.navigate(
          res.rol === 'ROLE_ADMIN' || res.rol === 'ROLE_VENDEDOR'
            ? ['/admin/dashboard']
            : ['/pedidos']
        );
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Email o contraseña incorrectos.');
      },
    });
  }

  submitRegistro() {
    if (this.registroForm.invalid) return;
    this.loading.set(true);
    this.error.set(null);
    this.auth.register({
      nombre:   this.registroForm.value.nombre!,
      apellido: this.registroForm.value.apellido!,
      email:    this.registroForm.value.email!,
      password: this.registroForm.value.password!,
    }).subscribe({
      next: () => { this.loading.set(false); this.router.navigate(['/pedidos']); },
      error: () => { this.loading.set(false); this.error.set('Error al registrarse. Intenta con otro email.'); },
    });
  }
}
