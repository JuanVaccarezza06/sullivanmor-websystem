package com.sullivan.agency.sullivan_api_service.repositories.security;

import com.sullivan.agency.sullivan_api_service.models.entity.security.CredentialEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CredentialRepository extends JpaRepository<CredentialEntity,Long> {

    Optional<CredentialEntity> findByUsername(String username);

    Optional<CredentialEntity> findByUserEmail(String email);
}
