import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import CredentialLogIn from '../../../../core/models/auth/CredentialLogIn';
import { StatusCard } from '../../../../shared/components/ui/status-card/status-card';
import { AuthService } from '../../../../core/services/auth-service/auth-service';
import { environment } from '../../../../../environments/environment';

@Component({
  selector: 'app-log-in',
  imports: [ReactiveFormsModule, RouterLink, StatusCard],
  templateUrl: './log-in.html',
})
export class LogIn implements OnInit {
  /** Solo hay atajo de login si el environment define credenciales de desarrollo. */
  readonly isDevMode = !!environment.devLogin;

  formulario!: FormGroup;
  showPassword = false;

  loginLoading = false;

  statusMessage: string = '';
  statusType: 'success' | 'error' = 'success';

  constructor(
    private fb: FormBuilder,
    private router: Router,
    public authService: AuthService,
  ) {}

  ngOnInit(): void {
    this.formulario = this.fb.group({
      // El login solo exige que haya algo escrito (igual que el backend).
      // Las reglas de formato son del registro: aplicarlas aca bloquea cuentas
      // validas y le cuenta la politica de contrasenas a quien prueba.
      username: ['', [Validators.required, Validators.maxLength(100)]],
      password: ['', [Validators.required, Validators.maxLength(100)]],
      rememberMe: [false], // 👈 agrega el control al grupo
    });

    // Al iniciar, leer si hay usuario guardado
    this.cargarUsuarioRecordado();

    // Limpiar mensaje de estado al cambiar el formulario
    this.formulario.valueChanges.subscribe(() => {
      if (this.statusMessage) this.statusMessage = '';
    });
  }

  private cargarUsuarioRecordado(): void {
    const usuarioGuardado = localStorage.getItem('remembered_username');
    if (usuarioGuardado) {
      this.formulario.patchValue({
        username: usuarioGuardado,
        rememberMe: true,
      });
    }
  }

  get u() {
    return this.formulario.get('username')!;
  }
  get p() {
    return this.formulario.get('password')!;
  }

  onSumbit(): void {
    if (this.formulario.invalid) return;

    this.loginLoading = true;
    this.statusMessage = '';

    const { username, password, rememberMe } = this.formulario.value;

    // Guardar o limpiar según el estado del check
    if (rememberMe) {
      localStorage.setItem('remembered_username', username);
    } else {
      localStorage.removeItem('remembered_username');
    }

    const credential: CredentialLogIn = { username, password };

    this.authService.logIn(credential).subscribe({
      next: () => {
        this.loginLoading = false;
        this.router.navigate(['']);
      },
      error: (e) => {
        this.loginLoading = false;
        const message =
          e?.status === 429
            ? 'Demasiados intentos fallidos. Esperá unos minutos y volvé a probar.'
            : e?.status === 401
            ? 'El usuario o la contraseña son incorrectos. Verificá tus datos.'
            : 'Ocurrió un error inesperado. Intentá de nuevo más tarde.';
        this.statusMessage = message;
        this.statusType = 'error';
      },
    });
  }

  /**
   * Atajo de desarrollo: entra con la cuenta de administración sin tipear.
   *
   * Las credenciales viven en environment.development.ts, no acá. Angular
   * intercambia ese archivo en tiempo de compilación, así que en el build de
   * producción devLogin queda undefined: el botón no se muestra y, sobre todo,
   * las credenciales no aparecen en el JS público. Escribirlas en este archivo
   * las dejaba buscables en el bundle aunque el botón estuviera oculto.
   *
   * Para eliminarlo del todo: borrar este método, el bloque del template y la
   * clave devLogin de los dos environment.
   */
  autoLog(): void {
    const credential = environment.devLogin;
    if (!credential) return;

    this.loginLoading = true;
    this.statusMessage = '';

    this.authService.logIn(credential).subscribe({
      next: () => {
        this.loginLoading = false;
        this.router.navigate(['']);
      },
      error: (e) => {
        this.loginLoading = false;
        const message =
          e?.status === 401
            ? 'La cuenta de acceso rápido no existe en esta base de datos.'
            : 'Ocurrió un error inesperado. Intentá de nuevo más tarde.';
        this.statusMessage = message;
        this.statusType = 'error';
      },
    });
  }
}
