package com.sullivan.agency.sullivan_api_service.models.dtos.properties;

import com.sullivan.agency.sullivan_api_service.models.dtos.persons.owners.OwnerDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.geography.AddressDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.geography.ZoneDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.actor.OwnerEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.AddressEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.ZoneEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PropertyDTO {

    @Positive
    private Long id;

    @NotBlank
    @Size(max = 200)
    private String title;

    @NotBlank
    @Size(max = 2000)
    private String description;

    @PositiveOrZero
    private Double price;
    @PastOrPresent
    private LocalDate publicationDate;

    @NotNull
    @Max(value = 2025, message = "Year cannot be in the future")
    private Integer yearConstruction;

    @NotNull
    @Positive
    private Double areaStructure;

    @NotNull
    @Positive
    private Double totalArea;

    @NotNull
    @Min(0)
    @Max(50)
    private Integer rooms;

    @NotNull
    @Min(0)
    @Max(50)
    private Integer bathrooms;

    @NotNull
    @Min(0)
    @Max(50)
    private Integer bedrooms;

    @Min(value = -90, message = "La latitud no puede ser menor a -90")
    @Max(value = 90, message = "La latitud no puede ser mayor a 90")
    private Double latitude;

    @Min(value = -180, message = "La longitud no puede ser menor a -180")
    @Max(value = 180, message = "La longitud no puede ser mayor a 180")
    private Double longitude;

    @NotNull
    private CurrencyDTO currency;

    @NotNull(message = "The property type can not be null.")
    private PropertyTypeDTO propertyTypeDTO;

    @NotNull(message = "The operation type can not be null.")
    private OperationTypeDTO operationTypeDTO;

    @NotNull(message = "The amenities can not be null.")
    private List<AmenityDTO> amenitiesList;

    @NotNull(message = "The images can not be null.")
    private List<ImageDTO> imageDTOList;

    @NotNull
    private ZoneDTO zoneDTO;

    @NotNull
    private AddressDTO addressDTO;

    @NotNull
    @Valid
    private OwnerDTO ownerDTO;

    public PropertyEntity toEntity() {

        return PropertyEntity
                .builder()
                .title(this.getTitle())
                .description(this.getDescription())
                .publicationDate(this.getPublicationDate())
                .yearConstruction(this.getYearConstruction())
                .price(this.getPrice())
                .areaStructure(this.getAreaStructure())
                .totalArea(this.getTotalArea())
                .currency(    CurrencyEntity
                        .builder()
                        .isoCode(
                                this.currency
                                        .getIsoCode()
                        )  .name(
                                this.currency
                                        .getName()
                        )  .symbol(
                                this.currency
                                        .getSymbol()
                        )
                        .build())
                .propertyType(
                        PropertyTypeEntity
                                .builder()
                                .typeName(
                                        this.propertyTypeDTO
                                                .getTypeName()
                                )
                                .build()
                )
                .operationType(
                        OperationTypeEntity
                                .builder()
                                .operationName(
                                        this.operationTypeDTO
                                                .getOperationName()
                                )
                                .build()
                )
                .amenitiesList(
                        this.amenitiesList
                                .stream()
                                .map(value -> AmenityEntity
                                        .builder()
                                        .amenityName(value.getAmenityName())
                                        .isFeatured(value.getIsFeatured())
                                        .build()
                                )
                                .toList()
                )
                .addressEntity(
                        AddressEntity
                                .builder()
                                .mainStreet(
                                        this.addressDTO
                                                .getMainStreet()
                                )
                                .secondaryStreet(
                                        this.addressDTO
                                                .getSecondaryStreet()
                                )
                                .numbering(
                                        this.addressDTO
                                                .getNumbering()
                                )
                                .build()
                ).
                zone(
                        ZoneEntity
                                .builder()
                                .zoneName(
                                        this.zoneDTO
                                                .getZoneName()
                                )
                                .build()
                )
                .owner(
                        OwnerEntity
                                .builder()
                                .firstName(
                                        this.ownerDTO
                                                .getFirstName()
                                )
                                .surname(
                                        this.ownerDTO
                                                .getSurname()
                                )
                                .numberPhone(
                                        this.ownerDTO
                                                .getNumberPhone()
                                )
                                .email(
                                        this.ownerDTO
                                                .getEmail()
                                )
                                .createAt(this.ownerDTO
                                        .getCreatedAt()
                                )
                                .build()
                )
                .images(
                        this.imageDTOList
                                .stream()
                                .map(value -> ImageEntity.builder()
                                        .name(value.getName())
                                        .url(value.getUrl())
                                        .build())
                                .toList())
                .rooms(this.getRooms())
                .bathrooms(this.getBathrooms())
                .bedrooms(this.getBedrooms())
                .active(true)
                .build();
    }

}
