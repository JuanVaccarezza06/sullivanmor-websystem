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
public class MotiveDTO {

    @NotEmpty
    @Length(max = 100)
    private String motiveName;

}
