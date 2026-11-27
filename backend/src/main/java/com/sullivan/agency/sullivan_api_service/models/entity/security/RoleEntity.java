package com.sullivan.agency.sullivan_api_service.models.entity.security;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "tbl_role")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"credentials"})
public class RoleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "role_id")
    private Long id;

    @Column(name = "role_name", nullable = false, unique = true)
    private String name;

    // Relación con CredentialEntity (propietario en CredentialEntity)
    //
    // No se serializa, por dos motivos. Uno: cierra el ciclo
    // credential -> roles -> credentials -> roles ... que inflaba las respuestas
    // hasta que Jackson abortaba, ya con el HTTP 200 comprometido.
    // Dos: serializar esto desde /roles/find-all volcaría la lista completa de
    // usuarios de cada rol, que nadie necesita en esa respuesta.
    // El @ToString ya lo excluía por la misma razón.
    @JsonIgnore
    @ManyToMany(mappedBy = "roles", fetch = FetchType.LAZY)
    private Set<CredentialEntity> credentials = new HashSet<>();

}
