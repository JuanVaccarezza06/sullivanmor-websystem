package com.sullivan.agency.sullivan_api_service.repositories.geography;

import com.sullivan.agency.sullivan_api_service.models.entity.geography.AddressEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AddressRepository extends JpaRepository<AddressEntity,Long> {
//    Realizar query
    Optional<AddressEntity> findByMainStreetAndSecondaryStreetAndNumbering(String mainStreet,String secondaryStreet, Double numbering);
}
