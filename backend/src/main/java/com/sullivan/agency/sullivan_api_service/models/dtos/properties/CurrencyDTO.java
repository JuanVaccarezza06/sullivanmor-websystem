package com.sullivan.agency.sullivan_api_service.models.dtos.properties;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CurrencyDTO {

    @NotNull
    private String isoCode;

    @NotNull
    private String symbol;

    @NotNull
    private String name;

}