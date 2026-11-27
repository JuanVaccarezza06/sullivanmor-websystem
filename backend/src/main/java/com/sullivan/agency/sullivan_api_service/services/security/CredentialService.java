package com.sullivan.agency.sullivan_api_service.services.security;


import com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions.InvalidPasswordException;
import com.sullivan.agency.sullivan_api_service.models.dtos.credentials.security.ChangePasswordRequestDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.security.CredentialEntity;
import com.sullivan.agency.sullivan_api_service.repositories.security.CredentialRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
public class CredentialService {

    @Autowired
    private CredentialRepository credentialRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional(rollbackFor = Exception.class)
    public CredentialEntity saveOnlyCredential(CredentialEntity credential) {
        return credentialRepository.save(credential);
    }

    @Transactional(readOnly = true)
    public CredentialEntity findById(Long id) {
        return credentialRepository
                .findById(id)
                .orElseThrow(NullPointerException::new);
    }

    @Transactional(readOnly = true)
    public CredentialEntity findByUsername(String username) {
        return credentialRepository
                .findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("The credentials have not found."));
    }

    @Transactional(readOnly = true)
    public boolean existsThisUsername(String username) {
        return credentialRepository
                .findByUsername(username)
                .isPresent();
    }

    public void saveAndFlush(CredentialEntity credentialEntity) {
        credentialRepository.saveAndFlush(credentialEntity);
    }

    /**
     * Updates the user's password securely.
     * * @param username The username from the authenticated token.
     *
     * @param request The DTO containing current and new passwords.
     */
    @Transactional
    public void changePassword(String username, ChangePasswordRequestDTO request) {

        // 1. Fetch credentials from Database
        CredentialEntity credential = credentialRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User credentials not found for username: " + username));

        // 2. Security Check: Does the provided 'currentPassword' match the DB hash?
        if (!passwordEncoder.matches(request.getCurrentPassword(), credential.getPassword())) {
            throw new InvalidPasswordException("The current password provided is incorrect.");
        }

        // 3. Prevent reusing the exact same password (Optional but recommended)
        if (passwordEncoder.matches(request.getNewPassword(), credential.getPassword())) {
            throw new InvalidPasswordException("The new password cannot be the same as the current password.");
        }

        // 4. Hash the new password using BCrypt/Argon2
        String newPasswordHash = passwordEncoder.encode(request.getNewPassword());

        // 5. Update and Persist
        credential.setPassword(newPasswordHash);
        credentialRepository.save(credential);

        // Logs (avoid logging the password itself!)
        // log.info("Password successfully updated for user: {}", username);
    }
}
