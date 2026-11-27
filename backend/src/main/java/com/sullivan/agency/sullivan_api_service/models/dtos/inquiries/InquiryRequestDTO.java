package com.sullivan.agency.sullivan_api_service.models.dtos.inquiries;

import com.sullivan.agency.sullivan_api_service.models.dtos.persons.users.UserDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import org.hibernate.validator.constraints.Length;

/**
 * Lo que manda el formulario publico "Contactar al agente".
 *
 * Solo lo que el visitante puede decidir: a que propiedad, que mensaje y sus
 * datos de contacto. El estado lo pone el backend y la propiedad se busca por
 * id: el cliente ya no manda la propiedad entera.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class InquiryRequestDTO {

    @NotNull
    @Positive
    private Long propertyId;

    @NotBlank
    @Length(max = 2000)
    private String description;

    @NotNull
    @Valid
    private UserDTO user;
}
