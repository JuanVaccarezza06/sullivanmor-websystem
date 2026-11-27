package com.sullivan.agency.sullivan_api_service.models.dtos.properties;


import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OperationTypeDTO {

    @NotBlank
    private String operationName;

}
