package com.sullivan.agency.sullivan_api_service.repositories.properties;

import com.sullivan.agency.sullivan_api_service.models.entity.properties.PropertyEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PropertyRepository extends JpaRepository<PropertyEntity,Long> {

    Optional<PropertyEntity> findById(Long aLong);

    Page<PropertyEntity> findAll(Pageable pageable);
    List<PropertyEntity> findTop5ByOrderByPublicationDateDesc();

    // Spring traduce esto automáticamente a:
    // SELECT * FROM property WHERE latitude BETWEEN minLat AND maxLat
    // AND longitude BETWEEN minLng AND maxLng
    List<PropertyEntity> findByLatitudeBetweenAndLongitudeBetween(
            double minLat, double maxLat,
            double minLng, double maxLng
    );

    long countByPublicationDateBetween(LocalDate start, LocalDate end);
}
