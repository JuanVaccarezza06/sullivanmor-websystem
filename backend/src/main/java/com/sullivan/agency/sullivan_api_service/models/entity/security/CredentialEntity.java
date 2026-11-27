package com.sullivan.agency.sullivan_api_service.models.entity.security;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.sullivan.agency.sullivan_api_service.models.entity.actor.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;


@Entity
@Getter
@Setter
@ToString(exclude = "user")
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(
        name = "tbl_credential"
)
public class CredentialEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "credential_username",nullable = false,unique = true)
    private String username;

    // WRITE_ONLY: Jackson puede seguir escribiendo el campo al deserializar, pero
    // nunca lo incluye al serializar. Defensa en profundidad para que el hash no
    // termine en una respuesta HTTP aunque alguna regla de seguridad vuelva a fallar.
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "password",nullable = false)
    private String password;

    @Column(nullable = false)
    private LocalDate creationDate;

    // Lado inverso de la relación: no se serializa.
    // CredentialEntity.user -> UserEntity.credential -> CredentialEntity.user ...
    // es un ciclo, y GET /credential/{id} devuelve la entidad directamente: sin
    // esto, un unico registro generaba una respuesta de ~200 KB anidada 500
    // niveles, que ademas terminaba con HTTP 200 y un payload roto porque
    // Jackson aborta despues de haber comprometido la respuesta.
    @JsonIgnore
    @OneToOne(mappedBy = "credential")
    private UserEntity user;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "tbl_credential_role",
            joinColumns = @JoinColumn(name = "credential_id"),       // FK a CredentialEntity
            inverseJoinColumns = @JoinColumn(name = "role_id")        // FK a RoleEntity
    )
    private Set<RoleEntity> roles;

    /**
     * Unica forma de crear una credencial: para una cuenta NUEVA, con la
     * contrasena ya hasheada y un unico rol inicial. No existe un metodo que
     * reasigne usuario/contrasena o agregue roles a una credencial existente:
     * los roles solo los cambia el admin (RoleService.assignRoles, que los
     * reemplaza completos).
     */
    public static CredentialEntity forNewAccount(String username, String passwordHash, RoleEntity initialRole) {
        Set<RoleEntity> roles = new HashSet<>();
        roles.add(initialRole);
        return CredentialEntity.builder()
                .username(username)
                .password(passwordHash)
                .creationDate(LocalDate.now())
                .roles(roles)
                .build();
    }

    @PrePersist
    public void setCreationDate(){
        setCreationDate(LocalDate.now());
    }

    public void addRole(RoleEntity role){
        this.roles.add(role);
    }
}
