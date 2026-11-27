package com.sullivan.agency.sullivan_api_service.models.dtos.properties;

import jakarta.persistence.Column;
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
public class ImageDTO {

    @Length(max = 200)
    private String name;

    @Length(max = 500, message = "The url is so long")
    @NotNull
    @NotBlank
    private String url;

    @NotNull(message = "The image isPrimary boolean can not be null")
    private Boolean isPrimary;

    @NotNull(message = "The image position can not be null")
    private Integer position;
}
