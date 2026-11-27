package com.sullivan.agency.sullivan_api_service.models.entity.properties;

import com.sullivan.agency.sullivan_api_service.models.dtos.properties.AmenityDTO;
import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Entity
@Table(name = "tbl_amenity")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class AmenityEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String amenityName;

    @Column(nullable = false)
    private Boolean isFeatured = false;

    @ManyToMany(mappedBy = "amenitiesList")
    private Set<PropertyEntity> properties;

    public AmenityDTO toDTO() {
        return AmenityDTO.builder()
                .amenityName(this.getAmenityName())
                .isFeatured(this.getIsFeatured())
                .build();
    }
}