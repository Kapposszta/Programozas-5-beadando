import { inject } from '@angular/core';
import { HttpInterceptorFn } from '@angular/common/http';
import { AuthService } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const header = auth.getAuthHeader();

  if (!header) return next(req);

  const authReq = req.clone({
    setHeaders: { Authorization: header },
  });
  return next(authReq);
};
