package com.sullivan.agency.sullivan_api_service.models.dtos.inquiries;

import com.sullivan.agency.sullivan_api_service.models.dtos.persons.users.UserDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.properties.PropertyDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class InquiryDTO {

    @PositiveOrZero
    private Long id;

    @PastOrPresent
    private LocalDateTime createAt;

    @NotEmpty
    @Length(max = 2000)
    private String description;

    @NotNull
    private StateDTO state;

    @NotNull
    @Valid
    private UserDTO user;

    @NotNull
    @Valid
    private PropertyDTO propertyDTO;



}
