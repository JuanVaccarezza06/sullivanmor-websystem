package com.sullivan.agency.sullivan_api_service.models.dtos.geography;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AddressDTO {

    @NotBlank
    private String mainStreet;

    @NotBlank
    private String secondaryStreet;

    @NotNull
    @Positive
    private Double numbering;

}
