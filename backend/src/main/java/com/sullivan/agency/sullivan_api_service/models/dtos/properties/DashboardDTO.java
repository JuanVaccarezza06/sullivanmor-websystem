package com.sullivan.agency.sullivan_api_service.models.dtos.properties;

import java.util.List;

public record DashboardDTO(
        List<MetricDTO> metrics,
        List<PropertyDTO> topProperties,
        List<InquiryDTO> inquiries
) {
    // 1. Agregamos 'key' al inicio. Será algo como "PROPERTIES", "INQUIRIES", etc.
    public record MetricDTO(String key, String title, String value, String trend, String trendDirection) {
    }

    // Los otros records siguen igual...
    public record PropertyDTO(Long id, String name, String type, Double price, Integer views) {
    }

    public record InquiryDTO(Long id, String userName, String userEmail, String propertyName, String date) {
    }
}