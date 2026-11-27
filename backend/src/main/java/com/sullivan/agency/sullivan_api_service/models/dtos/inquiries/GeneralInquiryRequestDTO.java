package com.sullivan.agency.sullivan_api_service.models.dtos.inquiries;

import com.sullivan.agency.sullivan_api_service.models.dtos.persons.users.UserDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.validator.constraints.Length;

/**
 * Lo que manda el formulario publico de contacto. El estado lo pone el backend
 * y el motivo tiene que existir en el catalogo (no se crean motivos nuevos).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class GeneralInquiryRequestDTO {

    @NotBlank
    @Length(max = 2000)
    private String description;

    @NotBlank
    @Length(max = 100)
    private String motiveName;

    @NotNull
    @Valid
    private UserDTO user;
}
