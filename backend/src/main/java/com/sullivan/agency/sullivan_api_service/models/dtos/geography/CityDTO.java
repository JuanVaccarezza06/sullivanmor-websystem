package com.sullivan.agency.sullivan_api_service.models.dtos.geography;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.validator.constraints.Length;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CityDTO {

    @NotBlank
    @Length(max = 200)
    private String cityName;

    @NotNull
    private ProvinceDTO provinceDTO;

}
