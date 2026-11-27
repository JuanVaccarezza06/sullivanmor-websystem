# Sullivan Mór — Sistema web inmobiliario

Sistema completo para una inmobiliaria: sitio público con catálogo de propiedades y mapa, formularios de consulta, y un panel de administración para gestionar propiedades, consultas, usuarios y roles.

**Stack:** Java 21 · Spring Boot 3.4 · Spring Security 6 · Spring Session JDBC · JPA/Hibernate · MySQL 8 · Angular 20 · Tailwind · nginx · Docker Compose

---

## Funcionalidades

**Sitio público**
- Catálogo de propiedades con filtros (operación, tipo, zona, precio, ambientes) y paginación.
- Detalle de propiedad con galería de imágenes y ubicación en Google Maps.
- Consultas sobre una propiedad y consultas generales por motivo (venta, alquiler, tasación, etc.).
- Registro, inicio de sesión y edición del propio perfil.

**Panel de administración**
- Dashboard con métricas de propiedades y consultas.
- Alta, edición y baja de propiedades, con geocodificación automática de la dirección y subida de imágenes.
- Bandeja de consultas con estados (pendiente / contestado).
- Gestión de usuarios y asignación de roles.

---

## Arquitectura

```
Navegador ──► nginx (frontend, :4200)
                ├── /        → SPA Angular
                └── /api/*   → backend Spring Boot (:8080, red interna)
                                   └── MySQL 8 (volumen propio)
```

- **Mismo origen:** nginx sirve la SPA y reenvía `/api` al backend, así que no hace falta CORS. El backend no se publica en el host.
- **Base de datos:** el esquema lo mantiene Hibernate; las migraciones que necesitan datos viven en `docker/mysql-init/` y son idempotentes.

```
backend/    API REST (Spring Boot)
frontend/   SPA (Angular) + configuración de nginx
docker/     scripts SQL de inicialización y mantenimiento
```

---

## Seguridad

- **Sesiones del lado del servidor** con Spring Session JDBC: cookie `HttpOnly` y `SameSite=Lax`, sin tokens en `localStorage`. Revocar una sesión es borrar su fila: se hace al cerrar sesión, cambiar la contraseña, cambiar roles o eliminar la cuenta.
- **Autorización centralizada** en `SecurityConfig`, por ruta, con jerarquía de roles `ADMIN > AGENT > USER`. Todo lo que no está declarado se deniega.
- **Sin IDOR por diseño:** los endpoints de la propia cuenta (`/users/me`) toman la identidad de la sesión, nunca de un parámetro.
- **CSRF** con el patrón cookie `XSRF-TOKEN` / header `X-XSRF-TOKEN`.
- **Login resistente a fuerza bruta:** rate limit por IP en nginx y bloqueo temporal por usuario en el backend. El mensaje de error es el mismo exista o no el usuario.
- **Alta de cuentas en un único punto** (`AccountService`): email, teléfono y usuario son únicos; un registro nunca reutiliza ni modifica una cuenta existente.
- **Errores genéricos** hacia el cliente; el detalle queda solo en los logs.
- **Secretos fuera del código:** credenciales y API keys se leen de variables de entorno.

---

## Cómo levantarlo

Requisitos: Docker con Docker Compose.

1. **Variables del backend**

   ```bash
   cp .env.example .env
   ```

   Completá en `.env`:

   | Variable | Para qué |
   |---|---|
   | `DB_PASSWORD` | Contraseña de MySQL (root). |
   | `GOOGLE_MAPS_API_KEY` | Key con **Geocoding API**, para ubicar las propiedades. |
   | `ADMIN_USERNAME`, `ADMIN_EMAIL`, `ADMIN_PHONE`, `ADMIN_PASSWORD` | Cuenta de administrador que se crea al primer arranque. Sin `ADMIN_PASSWORD` no se crea. |

2. **Variables del frontend**

   ```bash
   cp frontend/src/environments/environment.example.ts frontend/src/environments/environment.ts
   cp frontend/src/environments/environment.example.ts frontend/src/environments/environment.development.ts
   ```

   Completá `googleMapsApiKey` (key con **Maps JavaScript API**, restringida por dominio), `mapId` e `imgBbKey`.

3. **Levantar**

   ```bash
   docker compose up -d --build
   ```

   La app queda en <http://localhost:4200>. El primer arranque de MySQL puede tardar unos minutos.

### Desarrollo sin Docker

- Backend: `cd backend && ./mvnw spring-boot:run` (necesita un MySQL y las variables de `.env` en el entorno).
- Frontend: `cd frontend && npm install && npm start`. El proxy de `ng serve` reenvía `/api` a `localhost:8080`.

---

## Autor

Juan Pablo Vaccarezza
