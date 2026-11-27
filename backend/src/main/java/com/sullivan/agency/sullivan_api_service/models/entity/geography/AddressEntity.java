package com.sullivan.agency.sullivan_api_service.models.entity.geography;

import com.sullivan.agency.sullivan_api_service.models.dtos.geography.AddressDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.PropertyEntity;
import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "tbl_address")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString()
public class AddressEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "main_street", nullable = false)
    private String mainStreet;

    @Column(name = "secondary_street")
    private String secondaryStreet;

    @Column(name = "numbering")
    private Double numbering;

    @OneToOne(mappedBy = "addressEntity")
    private PropertyEntity propertyEntity;

    public AddressDTO toDTO() {
        return AddressDTO
                .builder()
                .mainStreet(mainStreet)
                .secondaryStreet(secondaryStreet)
                .numbering(numbering)
                .build();
    }
}