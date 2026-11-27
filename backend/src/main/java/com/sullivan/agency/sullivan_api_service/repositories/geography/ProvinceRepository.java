package com.sullivan.agency.sullivan_api_service.repositories.geography;

import com.sullivan.agency.sullivan_api_service.models.entity.geography.CountryEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.ProvinceEntity;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProvinceRepository extends JpaRepository<ProvinceEntity, Long> {
    Optional<ProvinceEntity> findByProvinceNameAndCountry(String provinceName,
            CountryEntity country
    );

    Optional<ProvinceEntity> findByProvinceName(String provinceName);
}