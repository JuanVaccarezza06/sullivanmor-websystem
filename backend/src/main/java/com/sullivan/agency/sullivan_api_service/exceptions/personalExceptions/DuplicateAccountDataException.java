package com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions;

/**
 * El email, telefono o username ya pertenece a otra cuenta. Se responde 409 con
 * un mensaje generico (no dice cual de los tres choco).
 */
public class DuplicateAccountDataException extends RuntimeException {
    public DuplicateAccountDataException() {
        super("Account data already in use");
    }
}
