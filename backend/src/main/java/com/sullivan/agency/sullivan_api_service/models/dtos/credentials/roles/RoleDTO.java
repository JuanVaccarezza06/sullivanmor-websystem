package com.sullivan.agency.sullivan_api_service.models.dtos.credentials.roles;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RoleDTO {

    @NotNull
    @Positive
    private Long roleId;

    @NotBlank()
    @Size(min = 1, max = 50)
    private String roleName;

}
