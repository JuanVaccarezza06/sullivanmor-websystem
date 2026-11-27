package com.sullivan.agency.sullivan_api_service.models.entity.geography;

import com.sullivan.agency.sullivan_api_service.models.dtos.geography.CountryDTO;
import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Entity
@Table(name = "tbl_country")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CountryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String countryName;

    @OneToMany(mappedBy = "country")
    private Set<ProvinceEntity> provinces;

    public CountryDTO toDTO() {
        return CountryDTO.builder()
                .countryName(this.countryName)
                .build();
    }
}
