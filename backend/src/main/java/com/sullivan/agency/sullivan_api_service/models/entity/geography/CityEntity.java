package com.sullivan.agency.sullivan_api_service.models.entity.geography;

import com.sullivan.agency.sullivan_api_service.models.dtos.geography.CityDTO;
import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Entity
@Table(name = "tbl_city")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "zones")
public class CityEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "city_name")
    private String cityName; // camelCase field with explicit column name

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "province_id", nullable = false)
    private ProvinceEntity province;

    @OneToMany(mappedBy = "city")
    private Set<ZoneEntity> zones;

    public CityDTO toDTO() {
        return CityDTO.builder()
                .cityName(this.cityName)
                .provinceDTO(this.province
                        .toDTO()
                )
                .build();
    }
}