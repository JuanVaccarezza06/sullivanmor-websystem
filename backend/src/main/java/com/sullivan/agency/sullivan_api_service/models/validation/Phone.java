package com.sullivan.agency.sullivan_api_service.models.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.Pattern;

import java.lang.annotation.*;

/**
 * Unica regla de telefono de todo el sistema.
 *
 * Acepta los formatos que escribe una persona ("+54 9 223 555-1234",
 * "(223) 555 1234", "2235551234"): un "+" opcional al principio y despues
 * digitos, espacios, guiones, puntos o parentesis, con entre 6 y 25 caracteres.
 *
 * Reemplaza al @PositiveOrZero que habia sobre Strings, que rechazaba cualquier
 * telefono con espacios o guiones.
 */
@Pattern(regexp = "^\\+?[0-9 ()\\-.]{6,25}$")
@ReportAsSingleViolation
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Phone {
    String message() default "telefono invalido";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
