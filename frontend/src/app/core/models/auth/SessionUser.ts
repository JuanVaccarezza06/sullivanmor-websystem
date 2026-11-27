/** Respuesta de /auth/me, /auth/login y /auth/register. */
export default interface SessionUser {
  username: string;
  /** Roles efectivos, con la jerarquia ya aplicada (ej. un admin trae ROLE_ADMIN, ROLE_AGENT y ROLE_USER). */
  roles: string[];
}
