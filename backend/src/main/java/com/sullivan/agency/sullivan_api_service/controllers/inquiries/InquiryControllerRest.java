package com.sullivan.agency.sullivan_api_service.controllers.inquiries;

import com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.InquiryDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.InquiryRequestDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.StateDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.persons.users.UserFullDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.properties.PropertyDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.inquiries.InquiryEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.PropertyEntity;
import com.sullivan.agency.sullivan_api_service.services.inquiries.InquiryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;


import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.ArraySchema;

@RestController
@RequestMapping("/inquiry")
@Tag(name = "Inquiries", description = "Inquiry operations: a private endpoint accessible only by admins.")
public class InquiryControllerRest {

    @Autowired
    private InquiryService inquiryService;

    @Operation(summary = "Create a new inquiry (public form)")
    @PostMapping("/post")
    public ResponseEntity<InquiryDTO> save(@Valid @RequestBody InquiryRequestDTO request) {
        return ResponseEntity.ok(inquiryService.save(request).toDTO());
    }

    @PostMapping("/post-all")
    public ResponseEntity<List<InquiryDTO>> saveAll(
            @Valid
            @RequestBody List<InquiryDTO> inquiryDTOS
    ) {
        return ResponseEntity.ok(
                inquiryService
                        .saveAll(inquiryDTOS)
                        .stream()
                        .map(InquiryEntity::toDTO
                        ).collect(Collectors.toList()));
    }

    @Operation(
            summary = "Get inquiry by ID",
            description = "Retrieve a single inquiry by its unique ID",
            operationId = "getInquiryById",
            tags = {"Inquiries"}
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Inquiry found and returned",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = InquiryDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "404", description = "Inquiry not found")
    })
    @GetMapping("/find-by-id/{id}")
    public ResponseEntity<InquiryDTO> findById(
            @Parameter(
                    description = "ID of the inquiry to retrieve",
                    required = true,
                    example = "1001"
            )
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(inquiryService.findById(id).toDTO());
    }

    @GetMapping("/find-all")
    public ResponseEntity<PagedModel<EntityModel<InquiryDTO>>> findAll(
            @PageableDefault(page = 0, size = 8) Pageable pageable,
            PagedResourcesAssembler<InquiryDTO> assembler
    ) {
        // Tu lógica de servicio sigue idéntica
        Page<InquiryDTO> page = inquiryService.findAllPageables(pageable).map(InquiryEntity::toDTO);
        ;

        // 3. Convertimos la Page normal a PagedModel (HATEOAS)
        return ResponseEntity.ok(assembler.toModel(page));
    }

    @PutMapping("/put-state/{id}")
    public ResponseEntity<InquiryDTO> updateState(
            @PathVariable Long id,
            @RequestBody StateDTO stateDTO
    ) {
        InquiryEntity inquiry = inquiryService.putState(stateDTO,id);
        return ResponseEntity.ok(inquiry.toDTO());
    }

    @GetMapping("/search")
    public ResponseEntity<PagedModel<EntityModel<InquiryDTO>>> searchInquiries(
            @RequestParam String query, // El texto a buscar (email, nombre, tel)
            @RequestParam(required = false, defaultValue = "ALL") String state,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            PagedResourcesAssembler<InquiryDTO> assembler

    ) {
        Page<InquiryDTO> pageResult = inquiryService.searchInquiries(query, state, page, size);

        // Usas tu método o mapper existente para envolver la respuesta
        return ResponseEntity.ok(assembler.toModel(pageResult));
    }

}
