package com.sullivan.agency.sullivan_api_service.services.geography;

import com.sullivan.agency.sullivan_api_service.models.dtos.geography.CountryDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.geography.ProvinceDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.CountryEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.ProvinceEntity;
import com.sullivan.agency.sullivan_api_service.repositories.geography.ProvinceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ProvinceService {

    @Autowired
    private ProvinceRepository provinceRepository;
    @Autowired
    private CountryService countryService;

    @Transactional(rollbackFor = Exception.class)
    public ProvinceEntity save(ProvinceDTO dto) {
        // Primero asegúrate de tener la entidad Country
        CountryEntity country = countryService.save(dto.getCountryDTO());
        // Busca por province_name y country :contentReference[oaicite:15]{index=15}
        return provinceRepository
                .findByProvinceNameAndCountry(dto.getProvinceName(), country)
                .orElseGet(() ->
                        provinceRepository.save(
                                ProvinceEntity.builder()
                                        .id(null)
                                        .provinceName(dto.getProvinceName())
                                        .country(country)
                                        .build()
                        )
                );
    }


}

