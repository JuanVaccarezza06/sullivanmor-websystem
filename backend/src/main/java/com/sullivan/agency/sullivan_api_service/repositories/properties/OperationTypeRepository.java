package com.sullivan.agency.sullivan_api_service.repositories.properties;

import com.sullivan.agency.sullivan_api_service.models.entity.properties.OperationTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OperationTypeRepository extends JpaRepository<OperationTypeEntity, Long> {
    Optional<OperationTypeEntity> findByOperationName(String operationName);

}
