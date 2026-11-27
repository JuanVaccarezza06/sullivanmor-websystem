package com.sullivan.agency.sullivan_api_service.controllers.credentials;


import com.sullivan.agency.sullivan_api_service.models.entity.security.CredentialEntity;
import com.sullivan.agency.sullivan_api_service.services.security.CredentialService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.ArraySchema;

@RestController
@RequestMapping("/credential")
@Tag(name = "Credentials", description = "Operations for managing credentials: admin only")
public class CredentialControllerRest {

    @Autowired
    private CredentialService credentialService;

    @Operation(
            summary     = "Get credential by ID",
            description = "Retrieve a credential by its unique ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description  = "Credential found",
                    content      = @Content(
                            mediaType = "application/json",
                            schema    = @Schema(implementation = CredentialEntity.class)
                    )
            ),
            @ApiResponse(responseCode = "404", description = "Credential not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<CredentialEntity> findById(
            @Parameter(
                    description = "ID of the credential to retrieve",
                    required    = true,
                    example     = "1"
            )
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(credentialService.findById(id));
    }

}