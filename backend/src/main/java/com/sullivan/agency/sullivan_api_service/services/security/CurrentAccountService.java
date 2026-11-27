package com.sullivan.agency.sullivan_api_service.services.security;

import com.sullivan.agency.sullivan_api_service.models.entity.actor.UserEntity;
import com.sullivan.agency.sullivan_api_service.repositories.actors.UserRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Unica fuente de "quien soy". La identidad sale SIEMPRE de la sesion
 * autenticada, nunca de un email/username/id que mande el cliente: asi un
 * endpoint "propio" no tiene ningun identificador que se pueda manipular (IDOR).
 */
@Service
public class CurrentAccountService {

    private final UserRepository userRepository;

    public CurrentAccountService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** Cuenta de la sesion, o vacio si el visitante es anonimo. */
    @Transactional(readOnly = true)
    public Optional<UserEntity> find() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        return userRepository.findByCredentialUsername(auth.getName());
    }

    /** Cuenta de la sesion; si no hay sesion valida, 401. */
    @Transactional(readOnly = true)
    public UserEntity require() {
        return find().orElseThrow(() -> new InsufficientAuthenticationException("No session"));
    }
}
