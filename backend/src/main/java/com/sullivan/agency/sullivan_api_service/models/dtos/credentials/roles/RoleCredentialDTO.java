package com.sullivan.agency.sullivan_api_service.models.dtos.credentials.roles;


import com.sullivan.agency.sullivan_api_service.models.dtos.persons.users.UserFullDTO;
import jakarta.validation.constraints.NotNull;

import lombok.*;

import java.util.List;


@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RoleCredentialDTO {

    @NotNull
    private List<RoleDTO> roleDTOList;

    @NotNull
    private UserFullDTO userFullDTO;

}
