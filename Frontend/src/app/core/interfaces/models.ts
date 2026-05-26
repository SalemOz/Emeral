export interface AuthResponse {
  id: number;
  token: string;
  email: string;
  nombre: string;
  rol: string;
}


export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  nombre: string;
  apellido: string;
  email: string;
  password: string;
}

export interface Categoria {
  id: number;
  nombre: string;
}

export interface Producto {
  id: number;
  nombre: string;
  descripcion: string;
  precio: number;
  stock: number;
  imagenUrl: string;
  potenciaWatts: number;
  eficiencia: number;
  garantiaAnios: number;
  activo: boolean;
  categoria?: Categoria;
}

export interface PageResponse<T> {
  content: T[];
  totalPages: number;
  totalElements: number;
  number: number;
  size: number;
}

export interface ItemCarrito {
  producto: Producto;
  cantidad: number;
}

export interface DetallePedido {
  id: number;
  producto: { id: number; nombre: string };
  cantidad: number;
  precioUnitario: number;
  subtotal: number;
}

export interface Pedido {
  id: number;
  usuario?: { id: number; nombre: string; email: string };
  estado: 'PENDIENTE' | 'PAGADO' | 'ENVIADO' | 'ENTREGADO' | 'CANCELADO';
  total: number;
  direccionEnvio: string;
  metodoPago: string;
  detalles: DetallePedido[];
  createdAt: string;
}

export interface CotizacionRequest {
  consumoKwh: number;
}

export interface Cotizacion {
  id: number;
  consumoKwh: number;
  panelesRecomendados: number;
  costoEstimado: number;
}

export interface Usuario {
  id: number;
  nombre: string;
  apellido: string;
  email: string;
  rol: 'ROLE_ADMIN' | 'ROLE_VENDEDOR' | 'ROLE_CLIENTE';
  activo: boolean;
}
