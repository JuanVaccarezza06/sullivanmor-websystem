import { HttpErrorResponse } from '@angular/common/http';
import Swal from 'sweetalert2';

/**
 * Resultado de interpretar un error HTTP del backend en algo mostrable al usuario.
 */
export interface ParsedHttpError {
  /** Título corto para el modal (ej. "No se pudo guardar"). */
  title: string;
  /** Explicación en castellano de qué pasó. */
  summary: string;
  /** Detalle técnico línea por línea: errores de validación, causa, endpoint, etc. */
  details: string[];
  /** Código HTTP (0 = no hubo respuesta del servidor). */
  status: number;
}

/** Escapa HTML para que un mensaje del backend no pueda inyectar markup en el modal. */
function escapeHtml(value: unknown): string {
  return String(value ?? '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#039;');
}

/** Traduce el código HTTP a una explicación entendible. */
function summaryForStatus(status: number): string {
  switch (status) {
    case 0:
      return 'No se pudo contactar al servidor. Puede estar caído, o ser un problema de red o de CORS.';
    case 400:
      return 'El servidor rechazó los datos enviados por ser inválidos.';
    case 401:
      return 'Tu sesión expiró o no estás autenticado. Volvé a iniciar sesión.';
    case 403:
      return 'No tenés permisos para realizar esta operación.';
    case 404:
      return 'El recurso que intentás modificar no existe o fue eliminado.';
    case 409:
      return 'Conflicto con el estado actual de los datos (por ejemplo, un registro duplicado o en uso).';
    case 500:
      return 'Error interno del servidor. El backend falló procesando la petición.';
    default:
      return status >= 500
        ? 'El servidor tuvo un error procesando la petición.'
        : 'La petición no pudo completarse.';
  }
}

/**
 * Convierte cualquier error (HttpErrorResponse, Error, o lo que sea) en algo
 * con suficiente detalle como para diagnosticar qué salió mal.
 *
 * Contempla las formas que devuelve este backend:
 *  - ErrorDetail  -> { developer_message, timestap, error, fieldErrors? }
 *  - String plano -> DataIntegrityViolationException
 *  - { exceptionHandlingError } -> filtros de Spring Security
 */
export function parseHttpError(err: unknown, fallbackTitle = 'Ocurrió un error'): ParsedHttpError {
  const details: string[] = [];

  if (!(err instanceof HttpErrorResponse)) {
    const message = err instanceof Error ? err.message : String(err ?? 'Error desconocido');
    return {
      title: fallbackTitle,
      summary: 'Falló una operación antes de llegar al servidor.',
      details: [message],
      status: 0,
    };
  }

  const body = err.error;

  // Errores de validación campo por campo (los manda el GlobalExceptionHandler).
  if (body?.fieldErrors && typeof body.fieldErrors === 'object') {
    for (const [field, message] of Object.entries(body.fieldErrors)) {
      details.push(`${field}: ${message}`);
    }
  }

  // Mensaje del ErrorDetail del backend.
  if (typeof body?.developer_message === 'string' && body.developer_message.trim()) {
    details.push(body.developer_message.trim());
  }
  if (typeof body?.error === 'string' && body.error.trim()) {
    details.push(`Tipo: ${body.error.trim()}`);
  }

  // Respuestas de Spring Security (authenticationEntryPoint / accessDeniedHandler).
  if (typeof body?.exceptionHandlingError === 'string') {
    details.push(body.exceptionHandlingError);
  }

  // Cuerpo string plano (ej. DataIntegrityViolationException).
  if (typeof body === 'string' && body.trim()) {
    details.push(body.trim());
  }

  // Si no pudimos sacar nada del cuerpo, al menos mostramos el mensaje de Angular.
  if (details.length === 0 && err.message) {
    details.push(err.message);
  }

  details.push(`HTTP ${err.status} ${err.statusText || ''}`.trim());
  if (err.url) {
    details.push(`Endpoint: ${err.url}`);
  }

  return {
    title: fallbackTitle,
    summary: summaryForStatus(err.status),
    details,
    status: err.status,
  };
}

/**
 * Muestra el error en un modal de SweetAlert2, con el detalle técnico
 * dentro de un bloque desplegable para no abrumar de entrada.
 */
export function showHttpError(err: unknown, title = 'Ocurrió un error'): Promise<unknown> {
  const parsed = parseHttpError(err, title);

  const detailItems = parsed.details.map((line) => `<li>${escapeHtml(line)}</li>`).join('');

  return Swal.fire({
    icon: 'error',
    title: escapeHtml(parsed.title),
    html: `
      <p style="margin-bottom: 0.75rem;">${escapeHtml(parsed.summary)}</p>
      <details style="text-align: left; margin-top: 0.5rem;">
        <summary style="cursor: pointer; font-weight: 600; margin-bottom: 0.5rem;">
          Ver detalle técnico (${parsed.details.length})
        </summary>
        <ul style="text-align: left; font-size: 0.8rem; line-height: 1.5; word-break: break-word; padding-left: 1.2rem; margin-top: 0.5rem;">
          ${detailItems}
        </ul>
      </details>
    `,
    confirmButtonText: 'Entendido',
  });
}
