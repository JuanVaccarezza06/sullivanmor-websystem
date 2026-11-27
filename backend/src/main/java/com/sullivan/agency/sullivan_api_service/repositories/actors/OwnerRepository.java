package com.sullivan.agency.sullivan_api_service.repositories.actors;

import com.sullivan.agency.sullivan_api_service.models.entity.actor.OwnerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OwnerRepository extends JpaRepository<OwnerEntity,Long> {
    Optional<OwnerEntity> findByEmail(String email);

    Optional<OwnerEntity> findById(Long id);

    List<OwnerEntity> findAllBy();
}
