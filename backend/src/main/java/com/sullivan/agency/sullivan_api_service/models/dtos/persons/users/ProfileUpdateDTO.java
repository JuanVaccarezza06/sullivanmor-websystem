package com.sullivan.agency.sullivan_api_service.models.dtos.persons.users;

import com.sullivan.agency.sullivan_api_service.models.validation.Phone;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.validator.constraints.Length;

/**
 * Datos personales editables. No tiene id ni username: la cuenta a editar la
 * define la sesion (/users/me) o el admin (por ruta), nunca este cuerpo.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class ProfileUpdateDTO {

    @NotBlank
    @Length(max = 100)
    private String firstName;

    @NotBlank
    @Length(max = 100)
    private String surname;

    @NotBlank
    @Email
    @Length(max = 200)
    private String email;

    @NotBlank
    @Phone
    @Length(max = 50)
    private String numberPhone;
}
