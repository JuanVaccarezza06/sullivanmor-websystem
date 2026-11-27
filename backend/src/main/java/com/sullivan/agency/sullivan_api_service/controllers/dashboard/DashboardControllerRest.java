package com.sullivan.agency.sullivan_api_service.controllers.dashboard;

import com.sullivan.agency.sullivan_api_service.models.dtos.properties.DashboardDTO;
import com.sullivan.agency.sullivan_api_service.services.dashboard.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

@RestController
@RequestMapping("/api/dashboard")
// @CrossOrigin(origins = "http://localhost:4200") // Descomentar si tienes problemas de CORS
public class DashboardControllerRest {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/summary")
    public ResponseEntity<DashboardDTO> getSummary() {
        // Llamada real al servicio
        DashboardDTO data = dashboardService.getDashboardSummary();
        return ResponseEntity.ok(data);
    }
}