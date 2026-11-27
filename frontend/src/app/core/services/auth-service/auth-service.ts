import { HttpClient } from '@angular/common/http';
import { Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, catchError, firstValueFrom, map, of, tap } from 'rxjs';
import { environment } from '../../../../environments/environment';
import CredentialLogIn from '../../models/auth/CredentialLogIn';
import CredentialRegister from '../../models/auth/CredentialRegister';
import SessionUser from '../../models/auth/SessionUser';

/**
 * Estado de la sesion en el frontend.
 *
 * La sesion vive en el servidor: el navegador solo tiene la cookie SESSION,
 * HttpOnly, que JavaScript no puede leer ni robar. El front no guarda tokens:
 * pregunta "quien soy" (GET /auth/me) al arrancar y despues de login/registro,
 * y guarda esa respuesta en memoria.
 */
@Injectable({
  providedIn: 'root',
})
export class AuthService {
  readonly url: string = `${environment.urlAPI}/auth`;

  /** Usuario de la sesion actual, o null si es un visitante anonimo. */
  readonly session = signal<SessionUser | null>(null);

  constructor(
    private http: HttpClient,
    private router: Router,
  ) {}

  /** Se llama al iniciar la app (app.config.ts). Tambien deja la cookie XSRF-TOKEN. */
  loadSession(): Promise<void> {
    return firstValueFrom(
      this.http.get<SessionUser | null>(`${this.url}/me`).pipe(
        tap((user) => this.session.set(user ?? null)),
        map(() => undefined),
        catchError(() => {
          this.session.set(null);
          return of(undefined);
        }),
      ),
    );
  }

  logIn(credential: CredentialLogIn): Observable<SessionUser> {
    return this.http
      .post<SessionUser>(`${this.url}/login`, credential)
      .pipe(tap((user) => this.session.set(user)));
  }

  register(credential: CredentialRegister): Observable<SessionUser> {
    return this.http
      .post<SessionUser>(`${this.url}/register`, credential)
      .pipe(tap((user) => this.session.set(user)));
  }

  /** Cierra la sesion en el servidor (borra su fila) y vuelve al inicio. */
  logout(): void {
    this.http.post(`${this.url}/logout`, {}).subscribe({
      complete: () => this.afterLogout(),
      error: () => this.afterLogout(),
    });
  }

  /** Limpia el estado local cuando el servidor dice que la sesion ya no es valida. */
  clearSession(): void {
    this.session.set(null);
  }

  isLoggedIn(): boolean {
    return this.session() !== null;
  }

  getUsername(): string | null {
    return this.session()?.username ?? null;
  }

  hasRole(role: string): boolean {
    return this.session()?.roles.includes(role) ?? false;
  }

  hasRoleAdmin(): boolean {
    return this.hasRole('ROLE_ADMIN');
  }

  hasRoleAgent(): boolean {
    return this.hasRole('ROLE_AGENT');
  }

  private afterLogout(): void {
    this.session.set(null);
    // Pide una cookie XSRF-TOKEN nueva para el visitante anonimo.
    this.loadSession();
    this.router.navigate(['']);
  }
}
