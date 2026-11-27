package com.sullivan.agency.sullivan_api_service.models.dtos.persons.users;

import com.sullivan.agency.sullivan_api_service.models.validation.Phone;

import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDate;

@Getter
@Setter
@ToString()
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserDTO {

    @NotEmpty
    @Length(max = 100)
    private String firstName;

    @NotEmpty
    @Length(max = 100)
    private String surname;

    @NotEmpty
    @Email
    @Length(max = 200)
    private String email;

    @NotEmpty
    @Phone
    @Length(max = 50)
    private String numberPhone;

    @PastOrPresent
    private LocalDate createAt;
}
