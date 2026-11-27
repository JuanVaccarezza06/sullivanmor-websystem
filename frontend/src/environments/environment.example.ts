// ============================================================================
// PLANTILLA — este es el único archivo de environment versionado en git.
//
// Los otros dos (environment.ts y environment.development.ts) están en
// .gitignore porque llevan claves reales, así que un clon limpio del repo no
// los tiene y el build falla. Para arrancar:
//
//   cp src/environments/environment.example.ts src/environments/environment.ts
//   cp src/environments/environment.example.ts src/environments/environment.development.ts
//
// Después completá las claves y poné `production: false` en el de development.
//
// Cómo funciona el intercambio: el código siempre importa
// 'environments/environment'. Cuando compilás con la configuración
// `development` (ng serve), Angular reemplaza ese archivo por
// environment.development.ts según el bloque `fileReplacements` de
// angular.json. El build de producción (ng build) usa environment.ts tal cual.
//
// Ojo con las claves del frontend: todo lo que esté acá termina en el bundle
// público y es visible para cualquier visitante. No son secretos. Protegelas
// restringiéndolas por dominio y cuota en la consola del proveedor.
// ============================================================================

export const environment = {
  production: true,

  // URL base de la API: relativa, nginx (o el proxy de ng serve) la reenvia al backend.
  urlAPI: '/api',

  // Google Maps: restringir por dominio en console.cloud.google.com
  googleMapsApiKey: 'TU_GOOGLE_MAPS_API_KEY',
  mapId: 'TU_MAP_ID',

  // ImgBB: clave de 32 caracteres hexadecimales
  imgBbKey: 'TU_IMGBB_KEY',
};
