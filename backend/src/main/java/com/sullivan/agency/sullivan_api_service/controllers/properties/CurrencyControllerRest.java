package com.sullivan.agency.sullivan_api_service.controllers.properties;

import com.sullivan.agency.sullivan_api_service.models.dtos.properties.CurrencyDTO;
import com.sullivan.agency.sullivan_api_service.services.properties.CurrencyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/currency")
public class CurrencyControllerRest {

    private final CurrencyService currencyService;

    public CurrencyControllerRest(CurrencyService currencyService) {
        this.currencyService = currencyService;
    }

    @GetMapping("/get/all-currencies")
    public ResponseEntity<List<CurrencyDTO>> getAllCurrencies() {
        return ResponseEntity.ok(currencyService.getAllCurrencies());
    }
}