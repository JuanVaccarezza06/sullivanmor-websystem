package com.sullivan.agency.sullivan_api_service.repositories.properties;

import com.sullivan.agency.sullivan_api_service.models.entity.properties.AmenityEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AmenityRepository extends JpaRepository<AmenityEntity, Long> {
    Optional<AmenityEntity> findByAmenityNameIgnoreCase(String amenityName);

    List<AmenityEntity> findByAmenityNameIn(List<String> names);
}