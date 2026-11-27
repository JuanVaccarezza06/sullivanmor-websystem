package com.sullivan.agency.sullivan_api_service.models.dtos.properties;

import com.sullivan.agency.sullivan_api_service.models.entity.properties.PropertyEntity;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FilterResult {
    private Boolean strictMode;
    private List<PropertyEntity> results;
}