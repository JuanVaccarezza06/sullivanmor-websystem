package com.sullivan.agency.sullivan_api_service.models.dtos.credentials.security;

import com.sullivan.agency.sullivan_api_service.models.validation.Phone;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;
import org.hibernate.validator.constraints.Length;

@Getter
@Setter
@ToString()
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegisterRequestDTO {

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

        @NotEmpty()
        @Length(min = 3, max = 50)
        private String username;

        @NotEmpty()
        @Length(min = 6, max = 100)
        private String password;

}
