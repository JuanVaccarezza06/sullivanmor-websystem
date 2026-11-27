package com.sullivan.agency.sullivan_api_service.repositories.inquiries;

import com.sullivan.agency.sullivan_api_service.models.entity.inquiries.StateEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StateRepository extends JpaRepository<StateEntity, Long> {

    Optional<StateEntity> findByStateName(String stateName);
}
