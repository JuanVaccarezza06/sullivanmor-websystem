package com.sullivan.agency.sullivan_api_service.models.entity.abstracts;

import com.sullivan.agency.sullivan_api_service.models.entity.actor.UserEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.inquiries.StateEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@MappedSuperclass
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
public abstract class Contact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private LocalDateTime createAt = LocalDateTime.now();

    @Column(nullable = false, length = 2000)
    private String description;

    @ManyToOne
    private StateEntity state;

    @Column(nullable = false)
    private Boolean active;

    /** Quien escribio la consulta: datos propios de la consulta, no una cuenta. */
    @Embedded
    private ContactInfo contact;

    /**
     * Cuenta registrada que mando la consulta, si la mando con sesion iniciada.
     * Opcional. Sale SIEMPRE de la sesion, nunca de lo que manda el cliente.
     */
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = true)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private UserEntity account;

    @PrePersist
    private void getOnActive() {
        if (this.active == null) this.active = true;
    }
}
