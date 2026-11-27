package com.sullivan.agency.sullivan_api_service.models.dtos.credentials.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Solo se valida que venga algo y un tope de largo. Las reglas de formato del
 * username/password son del registro: si el login exigiera otras, una cuenta
 * valida podria quedar sin poder entrar.
 */
@Getter
@Setter
@ToString(exclude = "password")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoginRequestDTO {
    @NotBlank
    @Size(max = 100)
    private String username;

    @NotBlank
    @Size(max = 100)
    private String password;
}
