import { Injectable, signal, computed } from '@angular/core';
import { Producto, ItemCarrito } from '../interfaces/models';

@Injectable({ providedIn: 'root' })
export class CarritoService {
  private readonly STORAGE_KEY = 'carrito';

  items = signal<ItemCarrito[]>(this.fromStorage());
  total = computed(() =>
    this.items().reduce((sum, i) => sum + i.producto.precio * i.cantidad, 0)
  );
  cantidad = computed(() => this.items().reduce((sum, i) => sum + i.cantidad, 0));

  agregar(producto: Producto) {
    const current = this.items();
    const idx = current.findIndex(i => i.producto.id === producto.id);
    if (idx >= 0) {
      const updated = [...current];
      updated[idx] = { ...updated[idx], cantidad: updated[idx].cantidad + 1 };
      this.set(updated);
    } else {
      this.set([...current, { producto, cantidad: 1 }]);
    }
  }

  quitar(productoId: number) {
    this.set(this.items().filter(i => i.producto.id !== productoId));
  }

  cambiarCantidad(productoId: number, delta: 1 | -1) {
    const current = this.items();
    const idx = current.findIndex(i => i.producto.id === productoId);
    if (idx < 0) return;
    const item = current[idx];
    const newQty = item.cantidad + delta;
    if (newQty <= 0) { this.quitar(productoId); return; }
    if (newQty > item.producto.stock) return;
    const updated = [...current];
    updated[idx] = { ...item, cantidad: newQty };
    this.set(updated);
  }

  vaciar() {
    this.set([]);
  }

  private set(items: ItemCarrito[]) {
    this.items.set(items);
    localStorage.setItem(this.STORAGE_KEY, JSON.stringify(items));
  }

  private fromStorage(): ItemCarrito[] {
    try {
      const raw = localStorage.getItem(this.STORAGE_KEY);
      return raw ? JSON.parse(raw) : [];
    } catch {
      return [];
    }
  }
}
