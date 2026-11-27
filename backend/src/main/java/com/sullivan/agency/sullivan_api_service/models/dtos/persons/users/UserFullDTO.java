package com.sullivan.agency.sullivan_api_service.models.dtos.persons.users;

import com.sullivan.agency.sullivan_api_service.models.validation.Phone;

import jakarta.persistence.Column;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.validator.constraints.Length;
import org.springframework.format.annotation.NumberFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@ToString()
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserFullDTO {

    @Positive
    private Long id;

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

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private LocalDate createAt = LocalDate.now();

    @NotEmpty
    @Length(max = 100)
    private String username;

}
