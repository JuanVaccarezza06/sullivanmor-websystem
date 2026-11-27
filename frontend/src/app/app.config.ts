import { ApplicationConfig, LOCALE_ID, inject, provideAppInitializer, provideBrowserGlobalErrorListeners, provideZoneChangeDetection } from '@angular/core';
import { provideRouter, withInMemoryScrolling } from '@angular/router';

import { routes } from './app.routes';
import { provideHttpClient, withInterceptors, withXsrfConfiguration } from '@angular/common/http';
import { authInterceptor } from './core/interceptors/auth.interceptor';
import { AuthService } from './core/services/auth-service/auth-service';

// 1. Importas las utilidades de localización y el paquete de Argentina
import { registerLocaleData } from '@angular/common';
import localeEsAr from '@angular/common/locales/es-AR';

import { provideAnimationsAsync } from '@angular/platform-browser/animations/async';

registerLocaleData(localeEsAr, 'es-AR');

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideRouter(routes,
      withInMemoryScrolling({
        scrollPositionRestoration: 'enabled', // Esto hace la magia (top)
        anchorScrolling: 'enabled',           // Opcional: permite usar anclas #id
      })
    ),
    // withXsrfConfiguration usa los nombres que pone Spring Security
    // (cookie XSRF-TOKEN -> header X-XSRF-TOKEN) en POST/PUT/DELETE al mismo origen.
    provideHttpClient(
      withInterceptors([ authInterceptor ]),
      withXsrfConfiguration({ cookieName: 'XSRF-TOKEN', headerName: 'X-XSRF-TOKEN' }),
    ),
    // Antes de mostrar nada, pregunta al backend si hay una sesion abierta.
    provideAppInitializer(() => inject(AuthService).loadSession()),
    provideAnimationsAsync(),
    { provide: LOCALE_ID, useValue: 'es-AR' }

  ]
};
