package com.sullivan.agency.sullivan_api_service.repositories.geography;

import com.sullivan.agency.sullivan_api_service.models.entity.geography.CityEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.ZoneEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ZoneRepository extends JpaRepository<ZoneEntity, Long> {
    Optional<ZoneEntity> findByZoneNameIgnoreCaseAndCity(String zoneName, CityEntity city);
    Optional<ZoneEntity> findByZoneName(String zoneName);
}
