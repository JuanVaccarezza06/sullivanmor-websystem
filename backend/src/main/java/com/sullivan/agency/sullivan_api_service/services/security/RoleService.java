package com.sullivan.agency.sullivan_api_service.services.security;

import com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions.NotCoincidenceException;
import com.sullivan.agency.sullivan_api_service.models.dtos.credentials.roles.RoleCredentialDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.credentials.roles.RoleDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.actor.UserEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.security.CredentialEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.security.RoleEntity;
import com.sullivan.agency.sullivan_api_service.repositories.actors.UserRepository;
import com.sullivan.agency.sullivan_api_service.repositories.security.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RoleService {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CredentialService credentialService;

    @Autowired
    private SessionRevocationService sessionRevocationService;

    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(RoleCredentialDTO roleCredentialDTO) {
        // 1. Obtener IDs y validar (Igual que antes)
        List<Long> roleIds = roleCredentialDTO.getRoleDTOList().stream()
                .map(RoleDTO::getRoleId)
                .toList();
        List<RoleEntity> rolesFound = roleRepository.findAllById(roleIds);

        if (rolesFound.size() != roleIds.size()) {
            throw new NotCoincidenceException("Some roles passed in the DTO were not found in the DB");
        }

        // 2. Buscar Credencial (Igual que antes)
        CredentialEntity credentialEntity = credentialService.findByUsername(
                roleCredentialDTO.getUserFullDTO().getUsername()
        );

        if (credentialEntity == null) throw new NotCoincidenceException("User not found");

        // --- AQUÍ ESTÁ EL CAMBIO ---

        // En lugar de luchar con la lista vieja (que es inmutable y da error),
        // creamos una NUEVA lista mutable (ArrayList) con los roles que queremos.
        List<RoleEntity> newRoles = new ArrayList<>(rolesFound);

        // Y simplemente la reemplazamos. Hibernate es inteligente y entenderá
        // que debe borrar las relaciones viejas y crear las nuevas.
        credentialEntity.setRoles(newRoles.stream().collect(Collectors.toSet()));

        // Guardamos
        credentialService.saveOnlyCredential(credentialEntity);
        // Los roles viven en la sesion: se cierran para que el cambio aplique ya.
        sessionRevocationService.revokeAll(credentialEntity.getUsername());

        /**
         * FIX: Resolved 'UnsupportedOperationException' when modifying the roles collection directly.
         * Instead of using clear()/addAll() on the existing immutable Hibernate proxy,
         * we create a new mutable Set and replace the entity's collection reference.
         * This forces Hibernate to trigger the necessary DELETE and INSERT SQL operations for synchronization.
         */
    }


    @Transactional(readOnly = true)
    public RoleEntity findByName(String name) {
        return roleRepository.findByName(name)
                .orElseThrow(NullPointerException::new);
    }

    @Transactional(readOnly = true)
    public RoleEntity findDefaultRole() {
        return roleRepository.findDefaultRole()
                .orElseThrow(NullPointerException::new);
    }

    @Transactional(readOnly = true)
    public RoleEntity findUserRole() {
        return roleRepository.findUserRole()
                .orElseThrow(NullPointerException::new);
    }

    @Transactional(readOnly = true)
    public List<RoleEntity> findAll() {
        return roleRepository.findAll();
    }
}

