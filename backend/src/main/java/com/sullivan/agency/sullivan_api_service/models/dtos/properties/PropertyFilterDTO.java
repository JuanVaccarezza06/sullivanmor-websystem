package com.sullivan.agency.sullivan_api_service.models.dtos.properties;

import com.sullivan.agency.sullivan_api_service.models.dtos.geography.ZoneDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PropertyFilterDTO {

    OperationTypeDTO operationTypeDTO;

    PropertyTypeDTO propertyTypeDTO;

    ZoneDTO zoneDTO;

    List<AmenityDTO> amenityDTOList;

    @PositiveOrZero
    Double minPrice;

    @PositiveOrZero
    Double maxPrice;

    @PositiveOrZero
    Integer rooms;
}
