package com.sullivan.agency.sullivan_api_service.services.security;

import com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions.DuplicateAccountDataException;
import com.sullivan.agency.sullivan_api_service.models.dtos.credentials.security.RegisterRequestDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.actor.UserEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.security.CredentialEntity;
import com.sullivan.agency.sullivan_api_service.repositories.actors.UserRepository;
import com.sullivan.agency.sullivan_api_service.repositories.security.CredentialRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * UNICO punto de creacion de cuentas del sistema.
 *
 * Regla: un email, un telefono y un username pertenecen a una sola cuenta. Si
 * cualquiera ya existe, el registro se rechaza; nunca se reutiliza ni se
 * modifica una cuenta existente. La base respalda la regla con indices UNIQUE
 * (user_email, user_phone, credential_username), asi que aun con dos registros
 * simultaneos el segundo falla.
 */
@Service
public class AccountService {

    private final UserRepository userRepository;
    private final CredentialRepository credentialRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    public AccountService(UserRepository userRepository,
                          CredentialRepository credentialRepository,
                          RoleService roleService,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.credentialRepository = credentialRepository;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(rollbackFor = Exception.class)
    public UserEntity register(RegisterRequestDTO request) {
        String email = request.getEmail().trim().toLowerCase();
        String phone = request.getNumberPhone().trim();
        String username = request.getUsername().trim();

        if (userRepository.existsByEmailIgnoreCase(email)
                || userRepository.existsByNumberPhone(phone)
                || credentialRepository.findByUsername(username).isPresent()) {
            throw new DuplicateAccountDataException();
        }

        CredentialEntity credential = CredentialEntity.forNewAccount(
                username,
                passwordEncoder.encode(request.getPassword()),
                roleService.findUserRole()
        );

        UserEntity user = UserEntity.builder()
                .firstName(request.getFirstName().trim())
                .surname(request.getSurname().trim())
                .email(email)
                .numberPhone(phone)
                .createAt(LocalDate.now())
                .credential(credential)
                .build();
        credential.setUser(user);

        try {
            return userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            // Carrera entre dos registros con los mismos datos: gana el primero.
            throw new DuplicateAccountDataException();
        }
    }
}
