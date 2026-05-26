import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { adminGuard } from './core/guards/admin.guard';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./pages/home/home.page').then(m => m.HomePage),
  },
  {
    path: 'productos',
    loadComponent: () =>
      import('./pages/productos/productos.page').then(m => m.ProductosPage),
  },
  {
    path: 'productos/:id',
    loadComponent: () =>
      import('./pages/producto-detalle/producto-detalle.page').then(m => m.ProductoDetallePage),
  },
  {
    path: 'cotizador',
    loadComponent: () =>
      import('./pages/cotizador/cotizador.page').then(m => m.CotizadorPage),
  },
  {
    path: 'auth',
    loadComponent: () =>
      import('./pages/auth/auth.page').then(m => m.AuthPage),
  },
  {
    path: 'auth/callback',
    loadComponent: () =>
      import('./pages/auth-callback/auth-callback.page').then(m => m.AuthCallbackPage),
  },
  {
    path: 'carrito',
    loadComponent: () =>
      import('./pages/carrito/carrito.page').then(m => m.CarritoPage),
  },
  {
    path: 'checkout',
    loadComponent: () =>
      import('./pages/checkout/checkout.page').then(m => m.CheckoutPage),
    canActivate: [authGuard],
  },
  {
    path: 'pedidos',
    loadComponent: () =>
      import('./pages/pedidos/pedidos.page').then(m => m.PedidosPage),
    canActivate: [authGuard],
  },
  {
    path: 'admin',
    loadComponent: () =>
      import('./pages/admin/admin-layout').then(m => m.AdminLayout),
    canActivate: [authGuard, adminGuard],
    children: [
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./pages/admin/dashboard/dashboard.page').then(m => m.DashboardPage),
      },
      {
        path: 'productos',
        loadComponent: () =>
          import('./pages/admin/productos-admin/productos-admin.page').then(m => m.ProductosAdminPage),
      },
      {
        path: 'pedidos',
        loadComponent: () =>
          import('./pages/admin/pedidos-admin/pedidos-admin.page').then(m => m.PedidosAdminPage),
      },
      {
        path: 'usuarios',
        loadComponent: () =>
          import('./pages/admin/gestion-usuarios/gestion-usuarios.page').then(m => m.GestionUsuariosPage),
      },
      {
        path: 'reportes',
        loadComponent: () =>
          import('./pages/admin/reportes-admin/reportes-admin.page').then(m => m.ReportesAdminPage),
      },
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
    ],
  },
  {
    path: 'pedido-confirmado',
    loadComponent: () =>
      import('./pages/pedido-confirmado/pedido-confirmado.page').then(m => m.PedidoConfirmadoPage),
    canActivate: [authGuard],
  },
  { path: '**', redirectTo: '' },
];
