package com.sullivan.agency.sullivan_api_service.controllers.persons;

import com.sullivan.agency.sullivan_api_service.models.dtos.persons.owners.OwnerDTO;
import com.sullivan.agency.sullivan_api_service.services.actor.OwnerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/owner")
@Tag(name = "owner",    description = "Owner operations: a private endpoint accessible only by admins.")
public class OwnerControllerRest {

    @Autowired
    private OwnerService ownerService;

    @Operation(
            summary     = "Get owner by email",
            description = "Retrieve a single owner’s details using their email address",
            operationId = "getOwnerByEmail",
            tags        = { "Owners" }
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description  = "Owner found and returned",
                    content      = @Content(
                            mediaType = "application/json",
                            schema    = @Schema(implementation = OwnerDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description  = "Invalid email format"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description  = "Owner not found"
            )
    })
    @GetMapping("/find-by-email")
    public ResponseEntity<OwnerDTO> findByEmail(
            @Parameter(
                    description = "Email address of the owner to look up",
                    required    = true,
                    example     = "owner@example.com"
            )
            @RequestParam("email")
            @Email String email
    ){
        return ResponseEntity
                .ok(ownerService.findByEmail(email).toDTO());
    }

    @Operation(
            summary     = "Get owner by ID",
            description = "Fetch a single owner using their unique ID",
            operationId = "getOwnerById",
            tags        = { "Owners" }
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description  = "Owner found and returned",
                    content      = @Content(
                            mediaType = "application/json",
                            schema    = @Schema(implementation = OwnerDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description  = "Owner not found"
            )
    })
    @GetMapping("/find-by-id/{id}")
    public ResponseEntity<OwnerDTO> findById(
            @Parameter(
                    description = "Unique identifier of the owner",
                    required    = true,
                    example     = "42"
            )
            @PathVariable Long id
    ) {
        return ResponseEntity
                .ok(ownerService.findById(id).toDTO());
    }

    @Operation(
            summary     = "Create a new owner",
            description = "Add a new owner to the system",
            operationId = "createOwner",
            tags        = { "Owners" }
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description  = "Owner created successfully",
                    content      = @Content(
                            mediaType = "application/json",
                            schema    = @Schema(implementation = OwnerDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description  = "Invalid owner data"
            )
    })
    @PostMapping("/post")
    public ResponseEntity<OwnerDTO> save(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Owner data to create",
                    required    = true,
                    content     = @Content(
                            mediaType = "application/json",
                            schema    = @Schema(implementation = OwnerDTO.class)
                    )
            )
            @Valid
            @RequestBody OwnerDTO ownerDTO
    ) {
        return ResponseEntity
                .status(201)
                .body(ownerService.save(ownerDTO).toDTO());
    }

//        @Operation(
//                summary     = "Create multiple owners",
//                description = "Batch insert a list of OwnerDTO into the system",
//                operationId = "saveManyOwners",
//                tags        = { "Owners" }
//        )
//        @ApiResponses({
//                @ApiResponse(
//                        responseCode = "200",
//                        description  = "Owners created successfully"
//                ),
//                @ApiResponse(
//                        responseCode = "400",
//                        description  = "Invalid data in one or more OwnerDTO",
//                        content      = @Content(
//                                mediaType = "application/json"
//                        )
//                ),
//                @ApiResponse(
//                        responseCode = "500",
//                        description  = "Internal server error",
//                        content      = @Content(
//                                mediaType = "application/json"
//                        )
//                )
//        })
//        @PostMapping("/post-many")
//        public List<OwnerDTO> saveManyOwners(
//                @io.swagger.v3.oas.annotations.parameters.RequestBody(
//                        description = "JSON array of OwnerDTO objects",
//                        required    = true,
//                        content     = @Content(
//                                mediaType = "application/json",
//                                array     = @ArraySchema(schema = @Schema(implementation = OwnerDTO.class))
//                        )
//                )
//                @Valid
//                @RequestBody
//                List<OwnerDTO> ownerDTOS
//        ) {
//            return ownerService
//                    .saveMany(ownerDTOS)
//                .stream()
//                .map(OwnerEntity::toDTO)
//                .toList();
//        }
}
