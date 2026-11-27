package com.sullivan.agency.sullivan_api_service.models.dtos.properties;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.validator.constraints.Length;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PropertyTypeDTO {

    @NotBlank
    @Length(max = 200)
    private String typeName;

}
