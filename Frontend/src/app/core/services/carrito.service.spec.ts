import { TestBed } from '@angular/core/testing';
import { CarritoService } from './carrito.service';
import { Producto } from '../interfaces/models';

const mockProducto: Producto = {
  id: 1, nombre: 'Panel X', descripcion: '', precio: 450, stock: 10,
  imagenUrl: '', potenciaWatts: 400, eficiencia: 20, garantiaAnios: 10,
  activo: true, categoria: { id: 1, nombre: 'Solar' },
};

describe('CarritoService', () => {
  let service: CarritoService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(CarritoService);
    service.vaciar();
  });

  it('agregar should add item to items signal', () => {
    service.agregar(mockProducto);
    expect(service.items().length).toBe(1);
    expect(service.items()[0].cantidad).toBe(1);
  });

  it('agregar same product twice should increment quantity', () => {
    service.agregar(mockProducto);
    service.agregar(mockProducto);
    expect(service.items().length).toBe(1);
    expect(service.items()[0].cantidad).toBe(2);
  });

  it('quitar should remove item from items', () => {
    service.agregar(mockProducto);
    service.quitar(mockProducto.id);
    expect(service.items().length).toBe(0);
  });

  it('total should calculate sum of precio * cantidad', () => {
    service.agregar(mockProducto);
    service.agregar(mockProducto);
    expect(service.total()).toBe(900);
  });
});