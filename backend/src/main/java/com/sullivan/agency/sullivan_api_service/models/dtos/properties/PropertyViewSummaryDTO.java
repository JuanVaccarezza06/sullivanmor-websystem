package com.sullivan.agency.sullivan_api_service.models.dtos.properties;

import com.sullivan.agency.sullivan_api_service.models.entity.properties.PropertyEntity;

public record PropertyViewSummaryDTO(
        PropertyEntity property,
        Long totalViews
) {}