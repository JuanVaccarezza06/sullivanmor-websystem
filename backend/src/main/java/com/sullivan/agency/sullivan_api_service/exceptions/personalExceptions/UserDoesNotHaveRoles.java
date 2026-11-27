package com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions;

public class UserDoesNotHaveRoles extends RuntimeException {
    public UserDoesNotHaveRoles(String message) {
        super(message);
    }

    public UserDoesNotHaveRoles() {
        super("The user does not have role in his credential.");
    }
}
