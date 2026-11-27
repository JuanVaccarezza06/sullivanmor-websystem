package com.sullivan.agency.sullivan_api_service.models.dtos.inquiries;

import com.sullivan.agency.sullivan_api_service.models.dtos.persons.users.UserDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GeneralInquiryDTO {

    @PositiveOrZero
    private Long id;

    @NotEmpty
    private LocalDateTime createAt;

    @NotEmpty
    @Length(max = 2000)
    private String description;

    @NotEmpty
    private StateDTO stateDTO;

    @NotNull
    @Valid
    private UserDTO userDTO;

    @NotEmpty
    private MotiveDTO motiveDTO;
}
