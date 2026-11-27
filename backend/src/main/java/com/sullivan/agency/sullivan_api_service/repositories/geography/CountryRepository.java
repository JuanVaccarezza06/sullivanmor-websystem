package com.sullivan.agency.sullivan_api_service.repositories.geography;

import com.sullivan.agency.sullivan_api_service.models.entity.geography.CountryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CountryRepository extends JpaRepository<CountryEntity, Long> {
    Optional<CountryEntity> findByCountryName(String countryName
    );
}