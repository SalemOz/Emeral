import { HttpInterceptorFn } from '@angular/common/http';

export const jwtInterceptor: HttpInterceptorFn = (req, next) => {
  if (req.url.includes('/api/auth/')) {
    return next(req);
  }
  const raw = localStorage.getItem('auth');
  if (!raw) return next(req);
  try {
    const { token } = JSON.parse(raw);
    const cloned = req.clone({
      setHeaders: { Authorization: `Bearer ${token}` },
    });
    return next(cloned);
  } catch {
    return next(req);
  }
};
