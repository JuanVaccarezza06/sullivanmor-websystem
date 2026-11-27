package com.sullivan.agency.sullivan_api_service.models.entity.abstracts;

import com.sullivan.agency.sullivan_api_service.models.dtos.persons.users.UserDTO;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

/**
 * Datos de contacto que deja quien manda una consulta.
 *
 * Viven dentro de la consulta, no en tbl_users: mandar una consulta no crea
 * ninguna cuenta. Sin UNIQUE a proposito: la misma persona puede mandar muchas
 * consultas con el mismo email o telefono.
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class ContactInfo {

    @Column(name = "contact_first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "contact_surname", nullable = false, length = 100)
    private String surname;

    @Column(name = "contact_email", nullable = false, length = 200)
    private String email;

    @Column(name = "contact_phone", nullable = false, length = 50)
    private String numberPhone;

    public static ContactInfo from(UserDTO dto) {
        return new ContactInfo(
                dto.getFirstName().trim(),
                dto.getSurname().trim(),
                dto.getEmail().trim().toLowerCase(),
                dto.getNumberPhone().trim()
        );
    }

    /** Se expone con la misma forma que antes (UserDTO) para no romper el panel. */
    public UserDTO toDTO() {
        return UserDTO.builder()
                .firstName(firstName)
                .surname(surname)
                .email(email)
                .numberPhone(numberPhone)
                .build();
    }
}
