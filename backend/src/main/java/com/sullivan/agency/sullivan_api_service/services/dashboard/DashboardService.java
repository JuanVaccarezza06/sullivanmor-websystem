package com.sullivan.agency.sullivan_api_service.services.dashboard;

// Asegúrate de importar tus entidades y repos correctos

import com.sullivan.agency.sullivan_api_service.config.MetricsCalculator;
import com.sullivan.agency.sullivan_api_service.models.dtos.properties.DashboardDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.properties.PropertyViewSummaryDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.inquiries.InquiryEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.PropertyEntity;
import com.sullivan.agency.sullivan_api_service.repositories.actors.UserRepository;
import com.sullivan.agency.sullivan_api_service.repositories.properties.PropertyRepository;
import com.sullivan.agency.sullivan_api_service.repositories.properties.PropertyViewRepository;
import com.sullivan.agency.sullivan_api_service.repositories.inquiries.InquiryRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;


@Service
public class DashboardService {

    @Autowired
    private PropertyRepository propertyRepo;

    @Autowired
    private InquiryRepository inquiryRepo;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PropertyViewRepository viewRepo; // <--- VITAL: El repo de auditoría

    @Transactional(readOnly = true)
    public DashboardDTO getDashboardSummary() {

        // --- 1. RANGOS ---
        LocalDate today = LocalDate.now();

        // Rango Mes Actual (LocalDate)
        LocalDate startThisMonthLD = today.withDayOfMonth(1);
        LocalDate endThisMonthLD = today;

        // Rango Mes Anterior (LocalDate)
        LocalDate startLastMonthLD = startThisMonthLD.minusMonths(1);
        LocalDate endLastMonthLD = endThisMonthLD.minusMonths(1);

        // UNICA EXCEPCIÓN: LocalDateTime para Inquiries (las únicas que cambiaste)
        LocalDateTime startThisMonthLDT = startThisMonthLD.atStartOfDay();
        LocalDateTime endThisMonthLDT = today.atTime(LocalTime.MAX);
        LocalDateTime startLastMonthLDT = startThisMonthLDT.minusMonths(1);
        LocalDateTime endLastMonthLDT = endThisMonthLDT.minusMonths(1);

        // --- 2. MÉTRICAS ---

        // A. PROPIEDADES (LocalDate)
        long totalPropsStock = propertyRepo.count();
        long newPropsThisMonth = propertyRepo.countByPublicationDateBetween(startThisMonthLD, endThisMonthLD);
        long newPropsLastMonth = propertyRepo.countByPublicationDateBetween(startLastMonthLD, endLastMonthLD);
        var propsMetric = MetricsCalculator.calculateTrend(newPropsThisMonth, newPropsLastMonth);

        // B. CONSULTAS (¡Estas sí usan LocalDateTime!)
        long totalInquiries = inquiryRepo.count();
        long inqThisMonth = inquiryRepo.countByCreateAtBetween(startThisMonthLDT, endThisMonthLDT);
        long inqLastMonth = inquiryRepo.countByCreateAtBetween(startLastMonthLDT, endLastMonthLDT);
        var inqMetric = MetricsCalculator.calculateTrend(inqThisMonth, inqLastMonth);

        // C. VISTAS (Volvemos a LocalDate para que no te tire el error de la imagen)
        long totalViews = viewRepo.count();
        long viewsThisMonth = viewRepo.countByViewedAtBetween(startThisMonthLD, endThisMonthLD);
        long viewsLastMonth = viewRepo.countByViewedAtBetween(startLastMonthLD, endLastMonthLD);
        var viewsMetric = MetricsCalculator.calculateTrend(viewsThisMonth, viewsLastMonth);

        // D. USUARIOS (LocalDate)
        long totalUsers = userRepository.count();
        long newUsersThisMonth = userRepository.countByCreateAtBetween(startThisMonthLD, endThisMonthLD);
        long newUsersLastMonth = userRepository.countByCreateAtBetween(startLastMonthLD, endLastMonthLD);
        var usersMetric = MetricsCalculator.calculateTrend(newUsersThisMonth, newUsersLastMonth);

        // --- 3. CONSTRUCCIÓN DEL DTO ---
        var metrics = List.of(
                new DashboardDTO.MetricDTO("PROPERTIES", "Propiedades", String.valueOf(totalPropsStock), propsMetric.percentOutput(), propsMetric.direction()),
                new DashboardDTO.MetricDTO("INQUIRIES", "Consultas", String.valueOf(totalInquiries), inqMetric.percentOutput(), inqMetric.direction()),
                new DashboardDTO.MetricDTO("VIEWS", "Vistas Totales", String.valueOf(totalViews), viewsMetric.percentOutput(), viewsMetric.direction()),
                new DashboardDTO.MetricDTO("USERS", "Usuarios", String.valueOf(totalUsers), usersMetric.percentOutput(), usersMetric.direction())
        );

        // --- 4. LISTADOS ---
        List<PropertyViewSummaryDTO> topViewedRaw = viewRepo.findTopPropertiesByViews();
        List<DashboardDTO.PropertyDTO> topProperties = topViewedRaw.stream()
                .limit(5)
                .map(dto -> {
                    PropertyEntity p = dto.property();
                    return new DashboardDTO.PropertyDTO(
                            p.getId(), p.getTitle(),
                            (p.getOperationType() != null) ? p.getOperationType().getOperationName() : "N/A",
                            p.getPrice(), dto.totalViews().intValue()
                    );
                }).toList();

        Pageable pageable = PageRequest.of(0, 5);
        List<InquiryEntity> inquiries = inquiryRepo.findRecentInquiriesWithDetails(pageable);

        List<DashboardDTO.InquiryDTO> latestInquiries = inquiries.stream()
                .map(i -> new DashboardDTO.InquiryDTO(
                        i.getId(),
                        i.getContact().getFirstName() + " " + i.getContact().getSurname(),
                        i.getContact().getEmail(),
                        (i.getProperty() != null) ? i.getProperty().getTitle() : "Sin Propiedad",
                        i.getCreateAt().toLocalDate().toString() // Limpiamos los ceros para el DTO
                )).toList();

        return new DashboardDTO(metrics, topProperties, latestInquiries);
    }
}