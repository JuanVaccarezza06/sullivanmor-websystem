package com.sullivan.agency.sullivan_api_service.controllers.properties;

import com.sullivan.agency.sullivan_api_service.models.dtos.geography.ZoneDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.properties.*;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.PropertyEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.PropertyViewEntity;
import com.sullivan.agency.sullivan_api_service.repositories.properties.PropertyViewRepository;
import com.sullivan.agency.sullivan_api_service.services.properties.PropertyService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.transaction.Transactional;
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
import java.util.Map;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

@RestController
@RequestMapping("/property")
@Tag(name = "Properties", description = "Property operations: a private endpoint accessible only by admins.")
public class PropertyControllerRest {

    @Autowired
    private PropertyService propertyService;

    @Autowired
    PropertyViewRepository propertyViewRepository;

    @Operation(
            summary = "Create a new property",
            description = "Save a property with full details"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Property saved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PropertyEntity.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Invalid property data"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @Transactional(rollbackOn = Exception.class)
    @PostMapping("/post")
    public ResponseEntity<PropertyDTO> save(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "All info about the property (full JSON payload)",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PropertyDTO.class)
                    )
            )
            @Valid
            @RequestBody PropertyDTO propertyDTO
    ) {
        return ResponseEntity.ok(propertyService.save(propertyDTO).toDTO());
    }

    @GetMapping("/find-by-address")
    public ResponseEntity<String> findByAddress() {
        return ResponseEntity.ok("This endpoint don't exist yet");
    }

    @GetMapping("/find-by-id/{id}")
    public ResponseEntity<PropertyDTO> findById(
            @PathVariable Long id
    ) {
        PropertyEntity property = propertyService.findById(id);
        PropertyDTO propertyDTO = property.toDTO();
        return ResponseEntity.ok(propertyDTO);
    }

    @GetMapping("/find-all")
    public ResponseEntity<PagedModel<EntityModel<PropertyDTO>>> findAll(
            @PageableDefault(page = 0, size = 8) Pageable pageable,
            PagedResourcesAssembler<PropertyDTO> assembler // 1. Inyectamos esto
    ) {
        // Tu lógica actual sigue igual
        Page<PropertyDTO> page = propertyService.findAll(pageable).map(PropertyEntity::toDTO);

        // 2. Convertimos la Page normal a un Modelo HATEOAS
        // Esto agrega automáticamente _links: self, next, prev, first, last
        return ResponseEntity.ok(assembler.toModel(page));
    }

    @Operation(
            summary = "Update a property",
            description = "Update an existing property identified by ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Property updated successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PropertyDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Invalid property data"),
            @ApiResponse(responseCode = "404", description = "Property not found")
    })
    @PutMapping("/update")
    public ResponseEntity<PropertyDTO> put(
            @Parameter(
                    description = "ID of the property to update",
                    required = true,
                    example = "1"
            )
            @Param("id") Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "PropertyDTO payload with updated data",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PropertyDTO.class)
                    )
            )
            @RequestBody @Valid PropertyDTO propertyDTO
    ) {

        return ResponseEntity.ok(propertyService.update(id, propertyDTO).toDTO());
    }

    // --- NUEVO: Endpoint Exclusivo para Auditoría ---
    // POST /api/properties/123/view
    @PostMapping("/{id}/view")
    public ResponseEntity<Void> registerView(@PathVariable Long id) {

        // 1. Buscamos la propiedad
        PropertyEntity property = propertyService.findById(id);

        // 2. Guardamos la visita en el historial
        propertyViewRepository.save(new PropertyViewEntity(property));

        // 3. Retornamos 200 OK (Sin cuerpo)
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Delete a property",
            description = "Delete a property by its ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Property deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Property not found")
    })
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Map<String, String>> deleteById(
            @Parameter(
                    description = "ID of the property to delete",
                    required = true,
                    example = "1"
            )
            @PathVariable("id") Long id
    ) {
        return propertyService.delete(id);
    }


    @PostMapping("/filter")
    public ResponseEntity<PagedModel<EntityModel<PropertyDTO>>> applyFilter(
            @RequestBody PropertyFilterDTO propertyFilterDTO,
            @RequestParam Integer page,
            @RequestParam Integer size,
            PagedResourcesAssembler<PropertyDTO> assembler // 2. Inyectamos el Assembler
    ) {
        Page<PropertyEntity> entityPage = propertyService.applyFilter(
                propertyFilterDTO.getOperationTypeDTO(),
                propertyFilterDTO.getPropertyTypeDTO(),
                propertyFilterDTO.getZoneDTO(),
                propertyFilterDTO.getMinPrice(),
                propertyFilterDTO.getMaxPrice(),
                propertyFilterDTO.getRooms(),
                propertyFilterDTO.getAmenityDTOList(),
                page,
                size
        );

        Page<PropertyDTO> dtoPage = entityPage.map(PropertyEntity::toDTO);

// 3. EL CAMBIO FINAL: Envolvemos la página normal en el modelo HATEOAS
        // Esto convierte automáticamente el JSON a formato HAL (_embedded y _links)
        return ResponseEntity.ok(assembler.toModel(dtoPage));
    }

    @PostMapping("/save-all")
    public ResponseEntity<String> saveAll(@RequestBody List<PropertyDTO> propertyDTOList) {

        propertyDTOList.forEach(value -> propertyService.save(value));

        return ResponseEntity.ok().body("All the properties are persisted.");
    }

    @GetMapping("/available-zones")
    public ResponseEntity<List<ZoneDTO>> findAllZones() {
        return ResponseEntity.ok().body(propertyService.findAllZones()
                .stream()
                .map(value -> ZoneDTO.builder()
                        .zoneName(value.getZoneName())
                        .cityDTO(value.getCity().toDTO())
                        .isFeatured(value.getIsFeatured())
                        .build())
                .toList()
        );
    }

    @GetMapping("/available-property-types")
    public ResponseEntity<List<PropertyTypeDTO>> findAllProperiesTypes() {

        return ResponseEntity.ok().body(propertyService.findAllPropertyTypeEntity()
                .stream()
                .map(value -> PropertyTypeDTO.builder()
                        .typeName(value.getTypeName())
                        .build())
                .toList()
        );

    }

    @GetMapping("/available-operation-types")
    public ResponseEntity<List<OperationTypeDTO>> findAllOperationTypes() {

        return ResponseEntity.ok().body(propertyService.findAllOperationTypes()
                .stream()
                .map(value -> OperationTypeDTO.builder()
                        .operationName(value.getOperationName())
                        .build())
                .toList()
        );
    }

    @GetMapping("/featured-properties")
    public ResponseEntity<List<PropertyDTO>> findFeaturedProperties() {
        List<PropertyDTO> list = propertyService.findFeaturedProperties().stream()
                .map(PropertyEntity::toDTO)
                .toList();

        // subList(0, 3) explotaba con IndexOutOfBoundsException (HTTP 500) si había
        // menos de 3 propiedades destacadas, que es justo el estado de una base recién
        // creada. Recortamos hasta donde alcance.
        return ResponseEntity.ok().body(list.subList(0, Math.min(3, list.size())));
    }

    @GetMapping("/{id}/nearby")
    public ResponseEntity<List<PropertyDTO>> getNearbyProperties(
            @PathVariable Long id,
            @RequestParam(name = "km", defaultValue = "20") double km
    ) {

        // Llamamos al método "sencillo" que creamos en el servicio
        List<PropertyDTO> nearbyProperties = propertyService.getNearbyPropertiesSimple(id, km);

        // Retornamos siempre 200 OK con la lista (vacía o llena)
        return ResponseEntity.ok(nearbyProperties);
    }
}