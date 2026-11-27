package com.sullivan.agency.sullivan_api_service.repositories.inquiries;

import com.sullivan.agency.sullivan_api_service.models.entity.inquiries.MotiveEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MotiveRepository extends JpaRepository<MotiveEntity,Long> {

    Optional<MotiveEntity> findByMotiveName(String motiveName);
}
