package com.sullivan.agency.sullivan_api_service.repositories.security;

import com.sullivan.agency.sullivan_api_service.models.entity.security.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<RoleEntity, Long> {

    Optional<RoleEntity> findByName(String name);

    @Query(" SELECT r " +
            " FROM RoleEntity r " +
            " WHERE r.name = 'DEFAULT' ")
    Optional<RoleEntity> findDefaultRole();

    @Query(" SELECT r " +
            " FROM RoleEntity r " +
            " WHERE r.name = 'USER' ")
    Optional<RoleEntity> findUserRole();
}
