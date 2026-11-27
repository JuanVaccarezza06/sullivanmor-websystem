package com.sullivan.agency.sullivan_api_service.services.geography;

import com.sullivan.agency.sullivan_api_service.models.dtos.geography.CountryDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.CountryEntity;
import com.sullivan.agency.sullivan_api_service.repositories.geography.CountryRepository;
import jakarta.validation.constraints.Null;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class CountryService {

    @Autowired
    private CountryRepository countryRepository;

    @Transactional
    public CountryEntity save(CountryDTO dto) {
        // Busca por country_name :contentReference[oaicite:14]{index=14}
        return countryRepository
                .findByCountryName(dto.getCountryName())
                .orElseGet(() ->
                        countryRepository.save(
                                CountryEntity.builder()
                                        .id(null)
                                        .countryName(dto.getCountryName())
                                        .build()
                        )
                );
    }


}

