import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth-service/auth-service';
import { environment } from '../../../environments/environment';

/**
 * Ya no adjunta ningun token: la sesion viaja sola en la cookie SESSION
 * (HttpOnly) y el header CSRF (X-XSRF-TOKEN) lo agrega Angular por defecto en
 * los POST/PUT/DELETE al mismo origen.
 *
 * Solo reacciona a un 401: la sesion vencio o fue revocada en el servidor.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  const isApiRequest = req.url.startsWith(environment.urlAPI);
  // Un 401 en login/registro es "credenciales invalidas", no "sesion vencida".
  const isAuthEndpoint = req.url.startsWith(`${environment.urlAPI}/auth/`);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401 && isApiRequest && !isAuthEndpoint && authService.isLoggedIn()) {
        authService.clearSession();
        router.navigate(['/login']);
      }
      if (error.status === 403) {
        console.warn('Acceso denegado por la API:', req.url);
      }
      return throwError(() => error);
    }),
  );
};
