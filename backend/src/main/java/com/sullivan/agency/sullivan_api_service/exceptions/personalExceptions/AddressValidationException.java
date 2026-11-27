package com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST) // Esto hace que devuelva 400 automáticamente
public class AddressValidationException extends RuntimeException {
  public AddressValidationException(String message) {
    super(message);
  }
}