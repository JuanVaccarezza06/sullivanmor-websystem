package com.sullivan.agency.sullivan_api_service.services.security;

import com.sullivan.agency.sullivan_api_service.models.entity.security.CredentialEntity;
import com.sullivan.agency.sullivan_api_service.repositories.security.CredentialRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final CredentialRepository credentialRepository;

    public CustomUserDetailsService(CredentialRepository credentialRepository) {
        this.credentialRepository = credentialRepository;
    }

    /**
     * UsernameNotFoundException (y no otra) a proposito: Spring la convierte en
     * el mismo BadCredentialsException que una contrasena incorrecta, asi el
     * login no revela si el usuario existe.
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        CredentialEntity credential = credentialRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));

        List<GrantedAuthority> authorities = credential.getRoles().stream()
                .map(role -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + role.getName()))
                .toList();
        if (authorities.isEmpty()) throw new UsernameNotFoundException("Invalid credentials");

        return new User(credential.getUsername(), credential.getPassword(), authorities);
    }
}
