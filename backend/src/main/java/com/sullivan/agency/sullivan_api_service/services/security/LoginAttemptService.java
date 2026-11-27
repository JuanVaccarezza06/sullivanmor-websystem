package com.sullivan.agency.sullivan_api_service.services.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Bloqueo temporal por usuario despues de varios logins fallidos.
 *
 * Se cuenta por el username que se intento, exista o no: asi un username
 * inexistente se comporta igual que uno real y el bloqueo no sirve para
 * averiguar que cuentas existen. Es temporal a proposito: un bloqueo permanente
 * le permitiria a cualquiera dejar al admin afuera.
 *
 * Complementa al limite por IP de nginx (limit_req en /api/auth/login).
 * Vive en memoria: alcanza para una sola instancia del backend.
 */
@Service
public class LoginAttemptService {

    private record Attempts(int failures, Instant lockedUntil) {}

    private final ConcurrentHashMap<String, Attempts> attempts = new ConcurrentHashMap<>();
    private final int maxFailures;
    private final Duration lockDuration;

    public LoginAttemptService(@Value("${app.login.max-failures:5}") int maxFailures,
                               @Value("${app.login.lock-minutes:15}") long lockMinutes) {
        this.maxFailures = maxFailures;
        this.lockDuration = Duration.ofMinutes(lockMinutes);
    }

    public boolean isLocked(String username) {
        Attempts a = attempts.get(key(username));
        return a != null && a.lockedUntil() != null && Instant.now().isBefore(a.lockedUntil());
    }

    public void registerFailure(String username) {
        attempts.compute(key(username), (k, a) -> {
            // Si el bloqueo anterior ya vencio, se empieza de cero.
            if (a == null || (a.lockedUntil() != null && Instant.now().isAfter(a.lockedUntil()))) {
                a = new Attempts(0, null);
            }
            int failures = a.failures() + 1;
            Instant lockedUntil = failures >= maxFailures ? Instant.now().plus(lockDuration) : null;
            return new Attempts(failures, lockedUntil);
        });
    }

    public void registerSuccess(String username) {
        attempts.remove(key(username));
    }

    private static String key(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }
}
