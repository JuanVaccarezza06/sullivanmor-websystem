package com.sullivan.agency.sullivan_api_service.controllers.properties;

import com.sullivan.agency.sullivan_api_service.models.dtos.geography.ZoneDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.ZoneEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.AmenityEntity;
import com.sullivan.agency.sullivan_api_service.services.geography.ZoneService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/zone")
public class ZoneControllerRest {

    @Autowired
    private ZoneService zoneService;

    @GetMapping("/all")
    public ResponseEntity<List<ZoneDTO>> findZones() {
        return ResponseEntity.ok().body(
                zoneService.findAll().stream()
                        .map(value -> ZoneDTO.builder()
                                .zoneName(value.getZoneName())
                                .cityDTO(value.getCity().toDTO())
                                .isFeatured(value.getIsFeatured())
                                .build())
                        .toList()
        );
    }

    @GetMapping("/get/find-by-name/{name}")
    public ResponseEntity<ZoneDTO> findByName(
            @PathVariable String name
    ) {
        ZoneEntity zoneEntity = zoneService.findByName(name);
        return ResponseEntity.ok().body(
                zoneEntity.toDTO()
        );
    }

    @PutMapping("/update/features")
    public ResponseEntity<?> updateFeatures(
            @RequestBody @Valid List<ZoneDTO> list
    ) {
        List<ZoneEntity> zoneEntities = new ArrayList<>();
        list.forEach((value) ->
                zoneEntities.add(zoneService.updateZone(value))
        );
        return ResponseEntity.ok().body(zoneEntities.stream().map(ZoneEntity::toDTO).toList());
    }


    @DeleteMapping("/delete/{name}")
    public ResponseEntity<Map<String, String>> deleteByName(
            @PathVariable String name
    ) {
        ZoneEntity zoneEntity = zoneService.findByName(name);
        return zoneService.delete(zoneEntity.getId());
    }
}
