package com.sullivan.agency.sullivan_api_service.controllers.credentials;

import com.sullivan.agency.sullivan_api_service.models.dtos.credentials.roles.RoleCredentialDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.credentials.roles.RoleDTO;
import com.sullivan.agency.sullivan_api_service.services.security.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/roles")
public class RolesControllerRest {

    @Autowired
    private RoleService roleService;

    @Operation(summary = "Overwrite/Update user roles completely")
    @PutMapping("/assign-role") // Cambio sugerido a PUT por la naturaleza de "update"
    public ResponseEntity<RoleCredentialDTO> assignRole(@RequestBody @Valid RoleCredentialDTO credentialDTOList) {
        // Llamamos al nuevo método con lógica de sobreescritura
        roleService.assignRoles(credentialDTOList);
        return ResponseEntity.ok(credentialDTOList);
    }

    @Operation(summary = "Retrieve all roles")
    @GetMapping("/find-all")
    public ResponseEntity<List<RoleDTO>> findAll() {
        return ResponseEntity.ok().body(
                roleService
                        .findAll()
                        .stream()
                        .map(value ->
                                RoleDTO.builder()
                                        .roleId(value.getId())
                                        .roleName(value.getName())
                                        .build())
                        .toList()
        );
    }


}

