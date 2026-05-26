import { Injectable, signal, effect } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';

/**
 * Servicio para la gestión del idioma de la aplicación.
 *
 * Soporta tres idiomas: Español (es), Inglés (en) y Portugués (pt).
 * El idioma seleccionado se persiste en localStorage para mantenerlo
 * entre sesiones del usuario.
 *
 * Las traducciones son locales (archivos JSON en /assets/i18n/) — sin API externa.
 */
@Injectable({
  providedIn: 'root'
})
export class IdiomaService {

  /** Idiomas disponibles en la aplicación */
  readonly idiomasDisponibles = [
    { codigo: 'es', nombre: 'Español', bandera: '🇨🇴' },
    { codigo: 'en', nombre: 'English', bandera: '🇺🇸' },
    { codigo: 'pt', nombre: 'Português', bandera: '🇧🇷' }
  ];

  /** Signal con el código del idioma activo */
  readonly idiomaActual = signal<string>(this.obtenerIdiomaGuardado());

  constructor(private translate: TranslateService) {
    // Registrar los idiomas disponibles
    this.translate.addLangs(['es', 'en', 'pt']);
    this.translate.setDefaultLang('es');

    // Aplicar el idioma guardado al iniciar
    this.translate.use(this.idiomaActual());

    // Efecto reactivo: cuando cambia el signal, cambiar el idioma en ngx-translate
    effect(() => {
      const idioma = this.idiomaActual();
      this.translate.use(idioma);
      localStorage.setItem('emeralenergy_idioma', idioma);
    });
  }

  /**
   * Cambia el idioma activo de la aplicación.
   * El cambio es inmediato y se persiste en localStorage.
   *
   * @param codigo código de idioma: 'es', 'en' o 'pt'
   */
  cambiarIdioma(codigo: string): void {
    if (this.idiomasDisponibles.some(i => i.codigo === codigo)) {
      this.idiomaActual.set(codigo);
    }
  }

  /**
   * Obtiene el idioma guardado en localStorage.
   * Si no hay ninguno guardado, devuelve 'es' (español) por defecto.
   *
   * @returns código de idioma guardado o 'es' por defecto
   */
  private obtenerIdiomaGuardado(): string {
    const guardado = localStorage.getItem('emeralenergy_idioma');
    const validos = ['es', 'en', 'pt'];
    return guardado && validos.includes(guardado) ? guardado : 'es';
  }

  /**
   * Obtiene la información del idioma activo (nombre y bandera).
   *
   * @returns objeto con codigo, nombre y bandera del idioma actual
   */
  get idiomaInfo() {
    return this.idiomasDisponibles.find(i => i.codigo === this.idiomaActual())
      ?? this.idiomasDisponibles[0];
  }
}
