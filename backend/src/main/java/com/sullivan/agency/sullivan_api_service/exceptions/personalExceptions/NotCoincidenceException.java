package com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions;

public class NotCoincidenceException extends RuntimeException {
    public NotCoincidenceException(String message) {
        super(message);
    }

    public NotCoincidenceException() {
        super("The 'find by' had not coincidence in the database.");
    }
}
