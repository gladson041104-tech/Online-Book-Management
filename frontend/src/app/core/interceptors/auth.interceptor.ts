import { inject } from '@angular/core';
import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { tap } from 'rxjs';
import { AuthService } from '../services/auth.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith('/api/') || req.url === '/api/auth/login') return next(req);
  const auth = inject(AuthService);
  const token = auth.session()?.token;
  if (!token) return next(req);
  return next(req.clone({ setHeaders: { Authorization: 'Bearer ' + token } })).pipe(
    tap({
      error: (e: HttpErrorResponse) => {
        if (e.status === 401 && auth.session()?.token === token) auth.logout(true);
      },
    }),
  );
};
