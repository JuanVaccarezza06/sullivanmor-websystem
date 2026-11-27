package com.sullivan.agency.sullivan_api_service.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.CsrfTokenRequestHandler;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.util.StringUtils;

import java.util.function.Supplier;

/**
 * Proteccion CSRF para una SPA (Angular), segun la guia de Spring Security.
 *
 * Con sesion por cookie, el navegador manda la cookie solo; CSRF evita que otro
 * sitio aproveche eso. El backend deja el token en la cookie XSRF-TOKEN y
 * Angular lo devuelve en el header X-XSRF-TOKEN en cada POST/PUT/DELETE.
 */
final class SpaCsrfTokenRequestHandler implements CsrfTokenRequestHandler {

    private final CsrfTokenRequestHandler plain = new CsrfTokenRequestAttributeHandler();
    private final CsrfTokenRequestHandler xor = new XorCsrfTokenRequestAttributeHandler();

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, Supplier<CsrfToken> csrfToken) {
        // Proteccion BREACH para el token que se renderiza en respuestas.
        this.xor.handle(request, response, csrfToken);
        // Fuerza a generar la cookie en cada respuesta (Spring 6 la difiere).
        csrfToken.get();
    }

    @Override
    public String resolveCsrfTokenValue(HttpServletRequest request, CsrfToken csrfToken) {
        String headerValue = request.getHeader(csrfToken.getHeaderName());
        // Angular manda el valor crudo de la cookie en el header.
        return (StringUtils.hasText(headerValue) ? this.plain : this.xor)
                .resolveCsrfTokenValue(request, csrfToken);
    }
}
