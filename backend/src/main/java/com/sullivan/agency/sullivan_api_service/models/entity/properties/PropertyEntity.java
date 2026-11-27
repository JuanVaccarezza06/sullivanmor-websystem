package com.sullivan.agency.sullivan_api_service.models.entity.properties;

import com.sullivan.agency.sullivan_api_service.models.dtos.geography.AddressDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.geography.ZoneDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.properties.*;
import com.sullivan.agency.sullivan_api_service.models.entity.inquiries.InquiryEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.actor.OwnerEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.AddressEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.ZoneEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder // check if all entities have @Builder
@Table(name = "tbl_property")
public class PropertyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "property_name", nullable = false)
    private String title;

    @Column(name = "property_description", nullable = false, length = 2000)
    private String description;

    @Column(name = "property_publication_date", nullable = false)
    private LocalDate publicationDate;

    @Column(name = "property_year_construction", nullable = false)
    private Integer yearConstruction;

    @Column(name = "property_price", nullable = false)
    private Double price;

    @Column(name = "property_area", nullable = false)
    private Double areaStructure;

    @Column(name = "property_total_area", nullable = false)
    private Double totalArea;

    @Column(nullable = false)
    private Integer rooms;

    @Column(nullable = false)
    private Integer bathrooms;

    @Column(nullable = false)
    private Integer bedrooms;

    // --- NEW CAMPS FOR GEOCODING ---
    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "zone_id", nullable = false)
    private ZoneEntity zone;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "property_type_id", nullable = false)
    private PropertyTypeEntity propertyType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "operation_type_id", nullable = false)
    private OperationTypeEntity operationType;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "currency_code", nullable = false) // Sin restricciones de update aquí
    private CurrencyEntity currency;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "tbl_property_amenities",
            joinColumns = @JoinColumn(name = "property_id"),
            inverseJoinColumns = @JoinColumn(name = "amenity_id")
    )
    private List<AmenityEntity> amenitiesList;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.REMOVE)
    @JoinColumn(name = "address_id", unique = true)
    private AddressEntity addressEntity;

    @ManyToOne()
    @JoinColumn(name = "owner_id", nullable = false)
    private OwnerEntity owner;

    @Column(name = "property_activity", nullable = false)
    private Boolean active;

    @OneToMany(
            mappedBy = "property",
            fetch = FetchType.LAZY,
            cascade = CascadeType.REMOVE
    )
    private List<InquiryEntity> inquiryEntities;

    @OneToMany(mappedBy = "property",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<ImageEntity> images;

    public PropertyDTO toDTO() {
        return PropertyDTO.builder()
                .id(id)
                .title(title)
                .description(description)
                .price(price)
                .propertyTypeDTO(
                        new PropertyTypeDTO(
                                this.propertyType
                                        .getTypeName()
                        )
                )
                .operationTypeDTO(
                        new OperationTypeDTO(
                                this.operationType
                                        .getOperationName()
                        )
                )
                .amenitiesList(
                        this.amenitiesList
                                .stream()
                                .map(value -> AmenityDTO
                                        .builder()
                                        .amenityName(value.getAmenityName())
                                        .isFeatured(value.getIsFeatured())
                                        .build()
                                )
                                .toList()
                )
                .addressDTO(
                        AddressDTO.builder()
                                .mainStreet(
                                        this.addressEntity
                                                .getMainStreet()
                                )
                                .secondaryStreet(
                                        this.addressEntity
                                                .getSecondaryStreet()
                                )
                                .numbering(
                                        this.addressEntity
                                                .getNumbering()
                                )
                                .build()
                )
                .publicationDate(publicationDate)
                .zoneDTO(
                        new ZoneDTO(
                                this.zone.getZoneName(),
                                this.zone.getCity().toDTO()
                                ,this.zone.getIsFeatured()
                        )
                )
                .areaStructure(areaStructure)
                .currency(currency != null ? currency.toDTO() : null)
                .totalArea(totalArea)
                .rooms(rooms)
                .bathrooms(bathrooms)
                .bedrooms(bedrooms)
                .latitude(latitude)
                .longitude(longitude)
                .yearConstruction(yearConstruction)
                .ownerDTO(owner.toDTO())
                .imageDTOList(
                        images
                                .stream()
                                .map(ImageEntity::toDTO)
                                .toList()
                )
                .build();
    }


}
