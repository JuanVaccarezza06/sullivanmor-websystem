package com.sullivan.agency.sullivan_api_service.models.entity.properties;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@Getter
@Setter
@Table(name = "property_views")
public class PropertyViewEntity {

    // Constructor útil para crear registros rápido
    public PropertyViewEntity(PropertyEntity property) {
        this.property = property;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relación Many-To-One: Muchas visitas pertenecen a una propiedad
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false)
    private PropertyEntity property;

    @Column(nullable = false)
    private LocalDate viewedAt = LocalDate.now();
}