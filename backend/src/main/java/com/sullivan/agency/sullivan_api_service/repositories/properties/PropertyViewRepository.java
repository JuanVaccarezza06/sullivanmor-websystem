package com.sullivan.agency.sullivan_api_service.repositories.properties;

import com.sullivan.agency.sullivan_api_service.models.dtos.properties.PropertyViewSummaryDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.PropertyViewEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PropertyViewRepository extends JpaRepository<PropertyViewEntity, Long> {

    // 1. Contar visitas totales de una propiedad específica (Para mostrar en el detalle si quieres)
    Long countByPropertyId(Long propertyId);


    // 3. QUERY CLAVE: Top Propiedades más vistas (Ranking para el Dashboard)
    // Devuelve una lista de arrays: [ObjetoPropiedad, NumeroDeVistas]
    @Query("""
                SELECT new com.sullivan.agency.sullivan_api_service.models.dtos.properties.PropertyViewSummaryDTO(
                    pv.property, 
                    COUNT(pv)
                ) 
                FROM PropertyViewEntity pv 
                GROUP BY pv.property 
                ORDER BY COUNT(pv) DESC
            """)
    List<PropertyViewSummaryDTO> findTopPropertiesByViews();

    long countByViewedAtBetween(LocalDate start, LocalDate end);

}
