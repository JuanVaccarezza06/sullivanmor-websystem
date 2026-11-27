package com.sullivan.agency.sullivan_api_service.services.actor;

import com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions.NotCoincidenceException;
import com.sullivan.agency.sullivan_api_service.models.dtos.credentials.roles.RoleDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.persons.users.ProfileUpdateDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.persons.users.UserFullDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.actor.UserEntity;
import com.sullivan.agency.sullivan_api_service.repositories.actors.UserRepository;
import com.sullivan.agency.sullivan_api_service.repositories.inquiries.GeneralInquiryRepository;
import com.sullivan.agency.sullivan_api_service.repositories.inquiries.InquiryRepository;
import com.sullivan.agency.sullivan_api_service.repositories.security.CredentialRepository;
import com.sullivan.agency.sullivan_api_service.services.security.SessionRevocationService;
import com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions.DuplicateAccountDataException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Operaciones sobre cuentas YA existentes. La creacion de cuentas vive en un
 * unico lugar: AccountService.register.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final CredentialRepository credentialRepository;
    private final InquiryRepository inquiryRepository;
    private final GeneralInquiryRepository generalInquiryRepository;
    private final SessionRevocationService sessionRevocationService;

    public UserService(UserRepository userRepository,
                       CredentialRepository credentialRepository,
                       InquiryRepository inquiryRepository,
                       GeneralInquiryRepository generalInquiryRepository,
                       SessionRevocationService sessionRevocationService) {
        this.userRepository = userRepository;
        this.credentialRepository = credentialRepository;
        this.inquiryRepository = inquiryRepository;
        this.generalInquiryRepository = generalInquiryRepository;
        this.sessionRevocationService = sessionRevocationService;
    }

    // ------------------------------------------------------------------ lecturas

    @Transactional(readOnly = true)
    public UserEntity findById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new NotCoincidenceException("User not found"));
    }

    @Transactional(readOnly = true)
    public List<UserEntity> findAll() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<UserEntity> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Transactional(readOnly = true)
    public UserEntity findByUsername(String username) {
        return userRepository.findByCredentialUsername(username)
                .orElseThrow(() -> new NotCoincidenceException("User not found"));
    }

    @Transactional(readOnly = true)
    public Optional<UserEntity> findByUsernameInOptional(String username) {
        return userRepository.findByCredentialUsername(username);
    }

    @Transactional(readOnly = true)
    public UserEntity findByPhone(String phone) {
        return userRepository.findByNumberPhone(phone)
                .orElseThrow(() -> new NotCoincidenceException("User not found"));
    }

    @Transactional(readOnly = true)
    public Page<UserFullDTO> findAllFullUsers(Pageable pageable) {
        return userRepository.findAllUsersFullDTO(pageable);
    }

    @Transactional(readOnly = true)
    public Page<UserEntity> findByName(String name, Pageable pageable) {
        String term = name == null ? "" : name;
        return userRepository.findByFirstNameContainingIgnoreCaseOrSurnameContainingIgnoreCase(term, term, pageable);
    }

    @Transactional(readOnly = true)
    public List<RoleDTO> findRolesDTOByUsername(String username) {
        return findByUsername(username).getCredential().getRoles().stream()
                .map(role -> RoleDTO.builder().roleId(role.getId()).roleName(role.getName()).build())
                .toList();
    }

    // ------------------------------------------------------------- escrituras

    /**
     * Actualiza los datos personales de una cuenta. Lo usan /users/me (la cuenta
     * sale de la sesion) y el panel de admin (la cuenta la elige el admin).
     * newUsername solo lo pasa el admin; desde /users/me es siempre null.
     */
    @Transactional(rollbackFor = Exception.class)
    public UserEntity updateProfile(UserEntity user, ProfileUpdateDTO data, String newUsername) {
        String email = data.getEmail().trim().toLowerCase();
        String phone = data.getNumberPhone().trim();

        if (userRepository.existsByEmailIgnoreCaseAndIdNot(email, user.getId())
                || userRepository.existsByNumberPhoneAndIdNot(phone, user.getId())) {
            throw new DuplicateAccountDataException();
        }

        user.setFirstName(data.getFirstName().trim());
        user.setSurname(data.getSurname().trim());
        user.setEmail(email);
        user.setNumberPhone(phone);

        if (newUsername != null && !newUsername.isBlank()) {
            String oldUsername = user.getCredential().getUsername();
            String username = newUsername.trim();
            if (!username.equals(oldUsername)) {
                if (credentialRepository.findByUsername(username).isPresent()) {
                    throw new DuplicateAccountDataException();
                }
                user.getCredential().setUsername(username);
                // Las sesiones abiertas quedaron a nombre del username viejo.
                sessionRevocationService.revokeAll(oldUsername);
            }
        }
        return userRepository.save(user);
    }

    /**
     * Unico punto de borrado de cuentas. Las consultas que la cuenta mando se
     * conservan (tienen sus propios datos de contacto): solo se desvinculan.
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(UserEntity user) {
        String username = user.getCredential() != null ? user.getCredential().getUsername() : null;
        inquiryRepository.unlinkAccount(user.getId());
        generalInquiryRepository.unlinkAccount(user.getId());
        userRepository.delete(user);
        if (username != null) sessionRevocationService.revokeAll(username);
    }
}
