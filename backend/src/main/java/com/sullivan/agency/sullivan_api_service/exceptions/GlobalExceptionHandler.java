package com.sullivan.agency.sullivan_api_service.exceptions;

import com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * UNICO punto donde una excepcion se convierte en respuesta HTTP.
 *
 * Al cliente le llega un mensaje generico y el codigo correcto; el detalle
 * (clase, mensaje, SQL, stack) va solo al log. La unica excepcion son los
 * errores de validacion de @Valid: decir que campo esta mal no expone nada
 * interno y el formulario lo necesita.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ------------------------------------------------------------------ 400

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDetail> validation(MethodArgumentNotValidException e) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError fe : e.getBindingResult().getFieldErrors()) {
            fieldErrors.merge(fe.getField(), String.valueOf(fe.getDefaultMessage()), (a, b) -> a + "; " + b);
        }
        ErrorDetail body = new ErrorDetail("Validation failed", LocalDate.now(), "Bad request");
        body.setFieldErrors(fieldErrors);
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            HandlerMethodValidationException.class,
            ConstraintViolationException.class,
            IllegalArgumentException.class
    })
    public ResponseEntity<ErrorDetail> badRequest(Exception e) {
        return respond(HttpStatus.BAD_REQUEST, "Bad request", e);
    }

    @ExceptionHandler(InvalidPasswordException.class)
    public ResponseEntity<ErrorDetail> invalidPassword(InvalidPasswordException e) {
        return respond(HttpStatus.BAD_REQUEST, "Invalid password", e);
    }

    @ExceptionHandler(AddressValidationException.class)
    public ResponseEntity<ErrorDetail> invalidAddress(AddressValidationException e) {
        return respond(HttpStatus.BAD_REQUEST, "Invalid address", e);
    }

    // ------------------------------------------------------------- 401 / 403

    @ExceptionHandler({AuthenticationException.class, InsufficientAuthenticationException.class})
    public ResponseEntity<ErrorDetail> unauthorized(Exception e) {
        // Mismo mensaje para usuario inexistente y contrasena incorrecta.
        return respond(HttpStatus.UNAUTHORIZED, "Invalid credentials", e);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorDetail> forbidden(AccessDeniedException e) {
        return respond(HttpStatus.FORBIDDEN, "Forbidden", e);
    }

    // ------------------------------------------------------------------ 404

    @ExceptionHandler({
            NotCoincidenceException.class,
            EntityNotFoundException.class,
            NoSuchElementException.class,
            UserDoesNotHaveRoles.class,
            NoResourceFoundException.class,
            // Muchos servicios usan NullPointerException como "no encontrado".
            NullPointerException.class
    })
    public ResponseEntity<ErrorDetail> notFound(Exception e) {
        return respond(HttpStatus.NOT_FOUND, "Not found", e);
    }

    // ------------------------------------------------------------ 405 / 409 / 429

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorDetail> methodNotAllowed(HttpRequestMethodNotSupportedException e) {
        return respond(HttpStatus.METHOD_NOT_ALLOWED, "Method not allowed", e);
    }

    @ExceptionHandler({DuplicateAccountDataException.class, DataIntegrityViolationException.class})
    public ResponseEntity<ErrorDetail> conflict(Exception e) {
        return respond(HttpStatus.CONFLICT, "Conflict", e);
    }

    @ExceptionHandler(TooManyLoginAttemptsException.class)
    public ResponseEntity<ErrorDetail> tooManyAttempts(TooManyLoginAttemptsException e) {
        return respond(HttpStatus.TOO_MANY_REQUESTS, "Too many attempts, try again later", e);
    }

    // ------------------------------------------------------------------ 500

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDetail> unexpected(Exception e) {
        log.error("Unhandled exception", e);
        return new ResponseEntity<>(
                new ErrorDetail("Internal error", LocalDate.now(), "Internal error"),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private ResponseEntity<ErrorDetail> respond(HttpStatus status, String message, Exception e) {
        log.debug("{} -> {}: {}", e.getClass().getSimpleName(), status.value(), e.getMessage());
        return new ResponseEntity<>(new ErrorDetail(message, LocalDate.now(), message), status);
    }
}
