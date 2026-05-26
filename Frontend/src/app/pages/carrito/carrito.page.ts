import { TranslateModule } from '@ngx-translate/core';
import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CurrencyPipe, DecimalPipe } from '@angular/common';
import { CarritoService } from '../../core/services/carrito.service';

@Component({
  selector: 'app-carrito',
  standalone: true,
  imports: [TranslateModule, RouterLink, CurrencyPipe, DecimalPipe],
  templateUrl: './carrito.page.html',
})
export class CarritoPage {
  carrito = inject(CarritoService);
}
