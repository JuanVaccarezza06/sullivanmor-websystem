/**
 * Misma regla de telefono que el backend (@Phone): un "+" opcional y despues
 * digitos, espacios, guiones, puntos o parentesis, entre 6 y 25 caracteres.
 * Acepta "+54 9 223 555-1234", "(223) 555 1234" o "2235551234".
 */
export const PHONE_PATTERN = /^\+?[0-9 ()\-.]{6,25}$/;
