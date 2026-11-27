package com.sullivan.agency.sullivan_api_service.repositories.geography;

import com.sullivan.agency.sullivan_api_service.models.entity.geography.CityEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.ProvinceEntity;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CityRepository extends JpaRepository<CityEntity, Long> {
    Optional<CityEntity> findByCityNameAndProvince(String cityName,
            ProvinceEntity province
    );

    Optional<CityEntity> findByCityName(String cityName);
}
