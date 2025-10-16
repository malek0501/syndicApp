import { HttpRequest, HttpHandlerFn, HttpEvent, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';
import { catchError, Observable, throwError } from 'rxjs';
import { Router } from '@angular/router';

export const jwtInterceptor: HttpInterceptorFn = (req: HttpRequest<unknown>, next: HttpHandlerFn): Observable<HttpEvent<unknown>> => {
  const authService = inject(AuthService);
  const router = inject(Router);
  const token = authService.getToken();

  let modifiedReq = req;
  if (token) {
    modifiedReq = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`,
      },
    });
  }

  return next(modifiedReq).pipe(
    catchError((err) => {
      console.error('HTTP Error:', err.status, err.message, 'URL:', req.url);
      
      if (err.status === 401) {
        console.log('JWT Interceptor: 401 Unauthorized, logging out user');
        // Don't redirect if already on login page
        if (!router.url.includes('/login')) {
          authService.logout();
          router.navigate(['/login']);
        }
      }
      return throwError(() => err);
    })
  );
};
