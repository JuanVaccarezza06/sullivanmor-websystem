package com.sullivan.agency.sullivan_api_service.services.security;

import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.stereotype.Service;

/**
 * Unico lugar donde se revocan sesiones. Revocar = borrar la fila de la sesion
 * en SPRING_SESSION: la proxima peticion con esa cookie ya no esta autenticada.
 *
 * Se usa al cambiar la contrasena, al cambiar roles o username y al borrar una
 * cuenta.
 */
@Service
public class SessionRevocationService {

    private final FindByIndexNameSessionRepository<? extends Session> sessions;

    public SessionRevocationService(FindByIndexNameSessionRepository<? extends Session> sessions) {
        this.sessions = sessions;
    }

    /** Borra todas las sesiones del usuario. */
    public void revokeAll(String username) {
        revokeAllExcept(username, null);
    }

    /** Borra todas las sesiones del usuario salvo la indicada (la actual). */
    public void revokeAllExcept(String username, String keepSessionId) {
        sessions.findByPrincipalName(username).keySet().stream()
                .filter(id -> !id.equals(keepSessionId))
                .forEach(sessions::deleteById);
    }
}
