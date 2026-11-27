package com.sullivan.agency.sullivan_api_service.models.dtos.inquiries;

import jakarta.validation.constraints.NotEmpty;
import lombok.*;
import org.hibernate.validator.constraints.Length;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StateDTO {

    @NotEmpty
    @Length(max = 100)
    private String stateName;
}
