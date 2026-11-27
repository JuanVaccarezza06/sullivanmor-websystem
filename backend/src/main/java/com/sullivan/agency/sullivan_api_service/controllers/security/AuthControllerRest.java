package com.sullivan.agency.sullivan_api_service.controllers.security;

import com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions.TooManyLoginAttemptsException;
import com.sullivan.agency.sullivan_api_service.models.dtos.credentials.security.LoginRequestDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.credentials.security.RegisterRequestDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.credentials.security.SessionUserDTO;
import com.sullivan.agency.sullivan_api_service.services.security.AccountService;
import com.sullivan.agency.sullivan_api_service.services.security.CustomUserDetailsService;
import com.sullivan.agency.sullivan_api_service.services.security.LoginAttemptService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

/**
 * Login, registro y "quien soy". El logout lo resuelve Spring Security
 * (POST /auth/logout, ver SecurityConfig): invalida la sesion y su fila se borra.
 */
@RestController
@RequestMapping("/auth")
public class AuthControllerRest {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final AccountService accountService;
    private final CustomUserDetailsService userDetailsService;
    private final LoginAttemptService loginAttempts;
    private final RoleHierarchy roleHierarchy;

    public AuthControllerRest(AuthenticationManager authenticationManager,
                              SecurityContextRepository securityContextRepository,
                              AccountService accountService,
                              CustomUserDetailsService userDetailsService,
                              LoginAttemptService loginAttempts,
                              RoleHierarchy roleHierarchy) {
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.accountService = accountService;
        this.userDetailsService = userDetailsService;
        this.loginAttempts = loginAttempts;
        this.roleHierarchy = roleHierarchy;
    }

    @PostMapping("/login")
    public ResponseEntity<SessionUserDTO> login(@Valid @RequestBody LoginRequestDTO body,
                                                HttpServletRequest request,
                                                HttpServletResponse response) {
        String username = body.getUsername().trim();
        if (loginAttempts.isLocked(username)) throw new TooManyLoginAttemptsException();

        Authentication auth;
        try {
            auth = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(username, body.getPassword()));
        } catch (AuthenticationException e) {
            loginAttempts.registerFailure(username);
            // Siempre el mismo error, exista o no el usuario.
            throw new BadCredentialsException("Invalid credentials");
        }
        loginAttempts.registerSuccess(username);

        startSession(auth, request, response);
        return ResponseEntity.ok(toDto(auth));
    }

    /** Crea la cuenta (AccountService.register) y deja la sesion iniciada. */
    @PostMapping("/register")
    public ResponseEntity<SessionUserDTO> register(@Valid @RequestBody RegisterRequestDTO body,
                                                   HttpServletRequest request,
                                                   HttpServletResponse response) {
        accountService.register(body);

        UserDetails details = userDetailsService.loadUserByUsername(body.getUsername().trim());
        Authentication auth = UsernamePasswordAuthenticationToken.authenticated(
                details, null, details.getAuthorities());

        startSession(auth, request, response);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(auth));
    }

    /** Usuario de la sesion actual, o 204 si el visitante es anonimo. */
    @GetMapping("/me")
    public ResponseEntity<SessionUserDTO> me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(toDto(auth));
    }

    /**
     * Guarda la autenticacion en una sesion NUEVA. Se descarta la sesion previa
     * para evitar session fixation (que alguien fije un id de sesion antes del login).
     */
    private void startSession(Authentication auth, HttpServletRequest request, HttpServletResponse response) {
        HttpSession previous = request.getSession(false);
        if (previous != null) previous.invalidate();
        request.getSession(true);

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
    }

    private SessionUserDTO toDto(Authentication auth) {
        return new SessionUserDTO(
                auth.getName(),
                roleHierarchy.getReachableGrantedAuthorities(auth.getAuthorities()).stream()
                        .map(GrantedAuthority::getAuthority)
                        .distinct()
                        .sorted()
                        .toList());
    }
}
