package com.sullivan.agency.sullivan_api_service.services.geography;

import com.sullivan.agency.sullivan_api_service.models.dtos.geography.CityDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.geography.ProvinceDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.CityEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.ProvinceEntity;
import com.sullivan.agency.sullivan_api_service.repositories.geography.CityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class CityService {

    @Autowired
    private CityRepository cityRepository;
    @Autowired
    private ProvinceService provinceService;

    @Transactional(rollbackFor = Exception.class)
    public CityEntity save(CityDTO dto) {
        // Primero obten la entidad Province
        ProvinceEntity province = provinceService.save(dto.getProvinceDTO());
        // Busca por city_name y province :contentReference[oaicite:16]{index=16}
        return cityRepository
                .findByCityNameAndProvince(dto.getCityName(), province)
                .orElseGet(() ->
                        cityRepository.save(
                                CityEntity.builder()
                                        .id(null)
                                        .cityName(dto.getCityName())
                                        .province(province)
                                        .build()
                        )
                );
    }

}

