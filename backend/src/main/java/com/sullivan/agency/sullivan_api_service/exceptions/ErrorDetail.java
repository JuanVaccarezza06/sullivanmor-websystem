package com.sullivan.agency.sullivan_api_service.exceptions;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;


import java.time.LocalDate;
import java.util.Map;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ErrorDetail{
    private String developer_message;
    private LocalDate timestap;
    private String error;

    /**
     * Errores de validación campo por campo (campo -> motivo).
     * Solo se serializa cuando hay algo que informar, así el resto de las
     * respuestas de error no cambian de forma.
     */
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Map<String, String> fieldErrors;

    public ErrorDetail(String developer_message, LocalDate timestap, String error) {
        this.developer_message = developer_message;
        this.timestap = timestap;
        this.error = error;
    }
}
