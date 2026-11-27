package com.sullivan.agency.sullivan_api_service.controllers.inquiries;

import com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.StateDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.inquiries.StateEntity;
import com.sullivan.agency.sullivan_api_service.services.inquiries.StateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/state") // Ruta base para estados
public class StateControllerRest {

    @Autowired
    private StateService stateService;

    /**
     * Endpoint para traer todos los estados disponibles.
     * Uso: GET /state/find-all
     */
    @GetMapping("/find-all")
    public ResponseEntity<List<StateDTO>> findAll() {
        // 1. Llamamos al servicio (Asumo que stateService.findAll() existe)
        List<StateEntity> entities = stateService.findAll();

        // 2. Mapeamos de Entidad a DTO usando Stream
        List<StateDTO> dtos = entities.stream()
                .map(StateEntity::toDTO) // Asumo que tu entidad tiene el método toDTO()
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    // ... tu método findByName que hicimos antes ...
    @GetMapping("/find-by-name")
    public ResponseEntity<StateDTO> findByName(@RequestParam String name) {
        StateEntity stateEntity = stateService.findByName(name);
        return ResponseEntity.ok(stateEntity.toDTO());
    }
}