package com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions;

/** Usuario bloqueado temporalmente por logins fallidos. Se responde 429. */
public class TooManyLoginAttemptsException extends RuntimeException {
    public TooManyLoginAttemptsException() {
        super("Too many login attempts");
    }
}
