import { Component, inject, signal, ViewChild, ElementRef, HostListener } from '@angular/core';
import { RouterLink, RouterLinkActive, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { TranslateModule } from '@ngx-translate/core';
import { AuthService } from '../../core/services/auth.service';
import { CarritoService } from '../../core/services/carrito.service';
import { IdiomaService } from '../../core/services/idioma.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, CommonModule, TranslateModule],
  templateUrl: './navbar.component.html',
})
export class NavbarComponent {
  auth    = inject(AuthService);
  carrito = inject(CarritoService);
  router  = inject(Router);
  idioma  = inject(IdiomaService);

  menuOpen = signal(false);
  langOpen = signal(false);

  @ViewChild('langDropdown') langDropdownRef!: ElementRef;

  @HostListener('document:click', ['$event'])
  onDocumentClick(event: MouseEvent) {
    if (this.langOpen() && !this.langDropdownRef?.nativeElement.contains(event.target as Node)) {
      this.langOpen.set(false);
    }
  }

  toggleMenu() { this.menuOpen.update(v => !v); }
  toggleLang() { this.langOpen.update(v => !v); }

  cambiarIdioma(codigo: string) {
    this.idioma.cambiarIdioma(codigo);
    this.langOpen.set(false);
  }

  logout() {
    this.auth.logout();
    this.router.navigate(['/']);
  }
}
