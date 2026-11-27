package com.sullivan.agency.sullivan_api_service.models.dtos.credentials.security;

import java.util.List;

/**
 * Lo que el frontend necesita saber de la sesion actual. Reemplaza al JWT que
 * el front decodificaba: ahora la sesion vive en el servidor y el front solo
 * pregunta "quien soy" (GET /auth/me).
 */
public record SessionUserDTO(String username, List<String> roles) {}
