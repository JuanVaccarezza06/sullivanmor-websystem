package com.sullivan.agency.sullivan_api_service.controllers.properties;

import com.sullivan.agency.sullivan_api_service.models.dtos.properties.AmenityDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.AmenityEntity;
import com.sullivan.agency.sullivan_api_service.services.properties.AmenityService;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/amenity")
public class AmenityControllerRest {

    @Autowired
    private AmenityService amenityService;

    @PostMapping("/post")
    public ResponseEntity<AmenityDTO> save(@Valid @RequestBody AmenityDTO amenityDTO) {
        AmenityEntity entity = amenityService.save(amenityDTO);

        // Devolvemos la entidad (sea la nueva o la vieja encontrada)
        return ResponseEntity.ok(AmenityDTO.builder()
                .amenityName(entity.getAmenityName())
                .isFeatured(entity.getIsFeatured())
                .build());
    }


    @GetMapping("/get/find-by-name/{name}")
    public ResponseEntity<AmenityDTO> findByName(
            @PathVariable String name
    ) {
        AmenityEntity amenityEntity = amenityService.findByName(name);
        System.out.println(amenityEntity.toDTO());
        return ResponseEntity.ok()
                .body(
                        AmenityDTO.builder()
                                .amenityName(amenityEntity.getAmenityName())
                                .isFeatured(amenityEntity.getIsFeatured())
                                .build()
                );
    }

    @GetMapping("/all")
    public ResponseEntity<List<AmenityDTO>> findAmenities() {
        return ResponseEntity.ok().body(
                amenityService.findAll().stream()
                        .map(value -> AmenityDTO.builder()
                                .amenityName(value.getAmenityName())
                                .isFeatured(value.getIsFeatured())
                                .build())
                        .toList()
        );
    }

    @DeleteMapping("/delete/{name}")
    public ResponseEntity<Map<String, String>> deleteByName(
            @PathVariable String name
    ) {
        AmenityEntity amenityEntity = amenityService.findByName(name);
        return amenityService.delete(amenityEntity.getId());
    }

    @PutMapping("/update/features")
    public ResponseEntity<?> updateFeatures(
            @RequestBody @Valid List<AmenityDTO> list
    ) {
        List<AmenityEntity> amenityEntityList = new ArrayList<>();
        list.forEach((value) ->
                amenityEntityList.add(amenityService.updateAmenity(value))
        );
        return ResponseEntity.ok().body(amenityEntityList.stream().map(AmenityEntity::toDTO).toList());
    }
}
