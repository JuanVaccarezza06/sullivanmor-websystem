package com.sullivan.agency.sullivan_api_service.controllers.properties;

import com.sullivan.agency.sullivan_api_service.models.dtos.geography.ZoneDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.MotiveDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.properties.AmenityDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.ZoneEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.inquiries.MotiveEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.AmenityEntity;
import com.sullivan.agency.sullivan_api_service.services.geography.ZoneService;
import com.sullivan.agency.sullivan_api_service.services.inquiries.MotiveService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/motive")
public class MotiveControllerRest {

    @Autowired
    private MotiveService motiveService;

    @PostMapping("/post")
    public ResponseEntity<MotiveDTO> save(
            @Valid
            @RequestBody MotiveDTO motiveDTO
    ) {

        MotiveEntity motiveEntity = motiveService.save(motiveDTO);
        return ResponseEntity.ok()
                .body(
                        MotiveDTO.builder()
                                .motiveName(motiveDTO.getMotiveName())
                                .build()
                );
    }

    @GetMapping("/all")
    public ResponseEntity<List<MotiveDTO>> findMotives() {
        return ResponseEntity.ok().body(
                motiveService.findAll().stream()
                        .map(value -> MotiveDTO.builder()
                                .motiveName(value.getMotiveName())
                                .build())
                        .toList()
        );
    }

    @GetMapping("/get/find-by-name/{name}")
    public ResponseEntity<MotiveDTO> findByName(
            @PathVariable String name
    ) {
        MotiveEntity motiveEntity = motiveService.findByName(name);
        return ResponseEntity.ok().body(
                motiveEntity.toDTO()
        );
    }

    @DeleteMapping("/delete/{name}")
    public ResponseEntity<Map<String, String>> deleteByName(
            @PathVariable String name
    ) {
        MotiveEntity motiveEntity = motiveService.findByName(name);
        return motiveService.delete(motiveEntity.getId());
    }
}
