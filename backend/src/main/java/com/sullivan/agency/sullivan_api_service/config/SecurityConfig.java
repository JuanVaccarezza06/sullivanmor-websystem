package com.sullivan.agency.sullivan_api_service.config;

import com.sullivan.agency.sullivan_api_service.services.security.CustomUserDetailsService;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

/**
 * UNICO lugar donde se decide quien puede llamar a que.
 *
 * Reglas de diseno:
 *  1. Sesion del lado del servidor (Spring Session en MySQL) con cookie
 *     HttpOnly. Revocar una sesion = borrar su fila.
 *  2. La identidad sale de la sesion. Los endpoints "propios" viven bajo
 *     /users/me y no reciben ningun identificador: no hay IDOR posible.
 *     Cualquier endpoint que reciba el id/email/username de OTRA cuenta es de
 *     admin, y se protege aca por prefijo de ruta.
 *  3. Jerarquia de roles: ADMIN incluye AGENT, y AGENT incluye USER.
 *  4. Todo lo que no esta listado se rechaza (denyAll).
 *
 * No se usa @PreAuthorize: toda la autorizacion queda en este archivo.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String ADMIN = "ADMIN";
    private static final String AGENT = "AGENT";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   SecurityContextRepository securityContextRepository) throws Exception {
        http
                // Frontend y API se sirven desde el mismo origen (nginx hace de proxy
                // de /api), asi que no hace falta CORS.
                .cors(AbstractHttpConfigurer::disable)
                .csrf(csrf -> csrf
                        .csrfTokenRepository(csrfTokenRepository())
                        .csrfTokenRequestHandler(new SpaCsrfTokenRequestHandler()))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .securityContext(ctx -> ctx.securityContextRepository(securityContextRepository))
                .logout(logout -> logout
                        .logoutUrl("/auth/logout")
                        .invalidateHttpSession(true)   // borra la fila de la sesion
                        .clearAuthentication(true)
                        .deleteCookies("SESSION")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))

                .authorizeHttpRequests(auth -> auth
                        // El despacho interno a /error tiene que resolverse; si no,
                        // denyAll() enmascara los errores reales con un 403.
                        .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll()

                        // ==================== Publicos ====================
                        .requestMatchers(HttpMethod.POST, "/auth/login", "/auth/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/auth/me").permitAll()

                        .requestMatchers(HttpMethod.POST, "/inquiry/post", "/general-inquiry/post").permitAll()

                        .requestMatchers(HttpMethod.POST, "/property/filter", "/property/{id}/view").permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/property/find-all",
                                "/property/find-by-id/{id}",
                                "/property/{id}/nearby",
                                "/property/available-zones",
                                "/property/available-property-types",
                                "/property/available-operation-types",
                                "/property/featured-properties",
                                "/amenity/all", "/amenity/get/find-by-name/{name}",
                                "/zone/all", "/zone/get/find-by-name/{name}",
                                "/motive/all", "/motive/get/find-by-name/{name}",
                                "/currency/get/all-currencies").permitAll()

                        // ============ Cuenta propia (cualquier usuario logueado) ============
                        // La cuenta sale de la sesion (CurrentAccountService), nunca de la URL.
                        .requestMatchers("/users/me", "/users/me/**").authenticated()

                        // ============ Solo admin, dentro de prefijos de agente ============
                        .requestMatchers(HttpMethod.POST, "/inquiry/post-all", "/owner/post-many").hasRole(ADMIN)

                        // ==================== Agente (y admin) ====================
                        .requestMatchers("/inquiry/**", "/general-inquiry/**", "/state/**",
                                "/owner/**", "/api/dashboard/**").hasRole(AGENT)
                        .requestMatchers(HttpMethod.POST, "/property/post").hasRole(AGENT)
                        .requestMatchers(HttpMethod.PUT, "/property/update").hasRole(AGENT)
                        .requestMatchers(HttpMethod.DELETE, "/property/delete/{id}").hasRole(AGENT)
                        .requestMatchers(HttpMethod.GET, "/property/find-by-address").hasRole(AGENT)

                        // ==================== Admin ====================
                        // Todo /users/** (salvo /users/me) opera sobre cuentas AJENAS.
                        .requestMatchers("/users/**", "/roles/**", "/credential/**").hasRole(ADMIN)
                        .requestMatchers("/amenity/**", "/zone/**", "/motive/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.POST, "/property/save-all").hasRole(ADMIN)

                        // ==================== Fallback ====================
                        .anyRequest().denyAll())

                // Respuestas genericas: no dan pistas de por que se rechazo.
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, e) ->
                                writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized"))
                        .accessDeniedHandler((request, response, e) ->
                                writeError(response, HttpServletResponse.SC_FORBIDDEN, "Forbidden")));

        return http.build();
    }

    /**
     * Cookie XSRF-TOKEN legible por JavaScript (Angular la copia al header
     * X-XSRF-TOKEN). Path "/" para que la pagina, servida en "/", pueda leerla
     * aunque la API viva bajo "/api".
     */
    private static CookieCsrfTokenRepository csrfTokenRepository() {
        CookieCsrfTokenRepository repository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        repository.setCookiePath("/");
        return repository;
    }

    private static void writeError(HttpServletResponse response, int status, String error) throws java.io.IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\":\"" + error + "\"}");
    }

    /** ADMIN > AGENT > USER: un admin puede todo lo de un agente, y este todo lo de un usuario. */
    @Bean
    public RoleHierarchy roleHierarchy() {
        return RoleHierarchyImpl.withDefaultRolePrefix()
                .role(ADMIN).implies(AGENT)
                .role(AGENT).implies("USER")
                .build();
    }

    /** Guarda el SecurityContext en la sesion (que Spring Session persiste en MySQL). */
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(CustomUserDetailsService userDetailsService,
                                                       PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        // Usuario inexistente y contrasena incorrecta dan el mismo error.
        provider.setHideUserNotFoundExceptions(true);
        return new ProviderManager(provider);
    }
}
