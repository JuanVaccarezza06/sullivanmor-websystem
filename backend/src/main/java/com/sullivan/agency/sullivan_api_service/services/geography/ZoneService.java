package com.sullivan.agency.sullivan_api_service.services.geography;

import com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions.NotCoincidenceException;
import com.sullivan.agency.sullivan_api_service.models.dtos.geography.ZoneDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.properties.AmenityDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.CityEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.CountryEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.ProvinceEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.ZoneEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.AmenityEntity;
import com.sullivan.agency.sullivan_api_service.repositories.geography.ZoneRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ZoneService {

    @Autowired
    private ZoneRepository zoneRepository;
    @Autowired
    private CityService cityService;

    @Transactional(rollbackFor = Exception.class)
    public ZoneEntity save(ZoneDTO dto) {
        // 1. Resolver Ciudad
        CityEntity city = cityService.save(dto.getCityDTO());

        // 2. Limpieza de datos (Trim es vital)
        String cleanZoneName = dto.getZoneName().trim();

        // 3. Búsqueda robusta (IgnoreCase y Trimmed)
        return zoneRepository.findByZoneNameIgnoreCaseAndCity(cleanZoneName, city)
                .orElseGet(() -> {
                    // Doble chequeo o Log para debug
                    System.out.println("Creando nueva zona: " + cleanZoneName + " en " + city.getCityName());

                    return zoneRepository.save(
                            ZoneEntity.builder()
                                    .id(null)
                                    .zoneName(cleanZoneName) // Usamos el nombre limpio
                                    .city(city)
                                    .isFeatured(dto.getIsFeatured())
                                    .build()
                    );
                });
    }

    @Transactional(readOnly = true)
    public List<ZoneEntity> findAll() {
        List<ZoneEntity> list = zoneRepository.findAll();
        if (list.isEmpty()) throw new NullPointerException("There is no zones in data base.");
        return list;
    }

    @Transactional(readOnly = true)
    public ZoneEntity findThoseByName(String name) {
        Optional<ZoneEntity> opt = zoneRepository.findByZoneName(name);

        if (opt.isEmpty()) throw new NullPointerException("There is no an zone with this name." + name);
        return opt.get();
    }


    @Transactional(rollbackFor = Exception.class)
    public ZoneEntity updateZone(ZoneDTO dto) {

        Optional<ZoneEntity> z = zoneRepository.findByZoneName(dto.getZoneName());
        if (z.isEmpty()) {

            CityEntity city = CityEntity.builder()
                    .cityName(dto.getCityDTO().getCityName())
                    .province(
                            ProvinceEntity.builder()
                                    .provinceName(dto.getCityDTO().getProvinceDTO().getProvinceName())
                                    .country(
                                            CountryEntity.builder()
                                                    .countryName(dto.getCityDTO().getProvinceDTO().getCountryDTO().getCountryName())
                                                    .build()
                                    )
                                    .build()
                    )
                    .build();

            return zoneRepository.save(
                    ZoneEntity.builder()
                            .id(null)
                            .zoneName(dto.getZoneName())
                            .city(city)
                            .isFeatured(dto.getIsFeatured())
                            .build()
            );
        }
        ZoneEntity zoneEntity = z.get();
        zoneEntity.setZoneName(dto.getZoneName());
        zoneEntity.setIsFeatured(dto.getIsFeatured());
        return zoneEntity;
    }

    @Transactional(readOnly = true)
    public ZoneEntity findByName(String zoneName) {
        Optional<ZoneEntity> opt = zoneRepository.findByZoneName(zoneName);
        opt.orElseThrow(() -> new NotCoincidenceException("The zone with the name " + zoneName + " was not found"));
        return opt.get();
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<Map<String, String>> delete(Long id) {
        zoneRepository.deleteById(id);
        String msg = "The record with id " + id + " deleted successfully.";
        return ResponseEntity.ok(Collections.singletonMap("message", msg));
    }
}
