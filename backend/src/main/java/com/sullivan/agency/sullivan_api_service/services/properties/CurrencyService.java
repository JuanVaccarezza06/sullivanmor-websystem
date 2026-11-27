package com.sullivan.agency.sullivan_api_service.services.properties;

import com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions.NotCoincidenceException;
import com.sullivan.agency.sullivan_api_service.models.dtos.properties.CurrencyDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.CurrencyEntity;
import com.sullivan.agency.sullivan_api_service.repositories.properties.CurrencyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CurrencyService {

    @Autowired
    private CurrencyRepository currencyRepository;

    @Transactional(readOnly = true)
    public CurrencyEntity findByIsoCode(String isoCode) {
        if (isoCode == null || isoCode.trim().isEmpty()) {
            throw new IllegalArgumentException("El código ISO de la moneda no puede ser nulo o estar vacío");
        }

        return currencyRepository.findById(isoCode.toUpperCase())
                .orElseThrow(() -> new NotCoincidenceException("No se encontró ninguna moneda con el código: " + isoCode));
    }

    @Transactional(readOnly = true)
    public CurrencyDTO getCurrencyByIsoCode(String isoCode) {
        return findByIsoCode(isoCode).toDTO();
    }

    @Transactional(readOnly = true)
    public List<CurrencyDTO> getAllCurrencies() {
        List<CurrencyEntity> entities = currencyRepository.findAll();

        // Validación de negocio: si no hay datos, retornamos una lista vacía
        // (El controlador decidirá qué código HTTP devolver)
        if (entities.isEmpty()) {
            throw new NotCoincidenceException("There is no currencies in the database");
        }

        // Mapeo manual seguro de Entity a DTO
        return entities.stream()
                .map(entity -> new CurrencyDTO(
                        entity.getIsoCode(),
                        entity.getSymbol(),
                        entity.getName()
                ))
                .collect(Collectors.toList());
    }
}

