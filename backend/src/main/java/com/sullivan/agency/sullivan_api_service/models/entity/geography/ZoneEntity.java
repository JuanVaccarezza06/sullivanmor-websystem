package com.sullivan.agency.sullivan_api_service.models.entity.geography;

import com.sullivan.agency.sullivan_api_service.models.dtos.geography.ZoneDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.PropertyEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "tbl_zone", uniqueConstraints = {
        // Definimos que la pareja Nombre + Ciudad debe ser única
        @UniqueConstraint(columnNames = {"zone_name", "city_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "city")
public class ZoneEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String zoneName;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "city_id", nullable = false)
    private CityEntity city;

    @Column(nullable = false)
    private Boolean isFeatured = false;

    @OneToMany(mappedBy = "zone")
    private List<PropertyEntity> propertyEntity;

    public ZoneDTO toDTO() {
        return ZoneDTO.builder()
                .zoneName(this.getZoneName())
                .cityDTO(this.getCity().toDTO())
                .isFeatured(this.getIsFeatured())
                .build();
    }
}