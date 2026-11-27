package com.sullivan.agency.sullivan_api_service.models.entity.geography;

import com.sullivan.agency.sullivan_api_service.models.dtos.geography.ProvinceDTO;
import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Entity
@Table(name = "tbl_province")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "cities")

public class ProvinceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String provinceName;

    @ManyToOne()
    @JoinColumn(name = "country_id")
    private CountryEntity country;

    @OneToMany(mappedBy = "province")
    private Set<CityEntity> cities;

    public ProvinceDTO toDTO() {
        return ProvinceDTO.builder()
                .provinceName(this.provinceName)
                .countryDTO(this.country
                        .toDTO()
                )
                .build();
    }
}