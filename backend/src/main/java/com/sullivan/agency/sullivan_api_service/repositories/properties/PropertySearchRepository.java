package com.sullivan.agency.sullivan_api_service.repositories.properties;

import com.sullivan.agency.sullivan_api_service.models.entity.geography.ZoneEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.AmenityEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.OperationTypeEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.PropertyEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.PropertyTypeEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class PropertySearchRepository {

    @Autowired
    private EntityManager entityManager;

    public Page<PropertyEntity> findAllByFiltersStrict(
            OperationTypeEntity operationTypeEntity,
            PropertyTypeEntity propertyTypeEntity,
            ZoneEntity zone,
            List<AmenityEntity> amenityEntities,
            Double minPrice,
            Double maxPrice,
            Integer rooms,
            int page,   // Número de página (empieza en 0)
            int size    // Tamaño de página (ej. 10)
    ) {
        Pageable pageable = PageRequest.of(page, size);
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<PropertyEntity> countRoot = countQuery.from(PropertyEntity.class);

        applyFilters(cb, countQuery, countRoot, operationTypeEntity, propertyTypeEntity, zone, amenityEntities, minPrice, maxPrice, rooms);

        countQuery.select(countRoot.get("id").as(Long.class)).distinct(true);

        // Ejecutamos para saber el total
        List<Long> idResultList = entityManager.createQuery(countQuery).getResultList();
        long totalElements = idResultList.size();

        // ------------------------------------------------------------
        // PASO 2: VERIFICACIÓN DE FALLBACK (Lógica original)
        // ------------------------------------------------------------
        if (totalElements == 0) {
            // Si no hay resultados estrictos, retornamos vacío o llamamos al Relaxed.
            // NOTA: Si quieres mantener tu lógica de "Relaxed", descomenta la línea de abajo
            // y asegúrate de que ese método también devuelva un Page<PropertyEntity>.

            // return findAllByFiltersRelaxed(..., page, size);

            return Page.empty(pageable);
        }

        // ------------------------------------------------------------
        // PASO 3: QUERY DE DATOS (Traer la página actual)
        // ------------------------------------------------------------
        CriteriaQuery<PropertyEntity> dataQuery = cb.createQuery(PropertyEntity.class);
        Root<PropertyEntity> dataRoot = dataQuery.from(PropertyEntity.class);

        // Aplicamos EXACTAMENTE los mismos filtros
        applyFilters(cb, dataQuery, dataRoot, operationTypeEntity, propertyTypeEntity, zone, amenityEntities, minPrice, maxPrice, rooms);

        // Selección final
        dataQuery.select(dataRoot).distinct(true);

        // Ejecución paginada
        TypedQuery<PropertyEntity> typedQuery = entityManager.createQuery(dataQuery);
        typedQuery.setFirstResult((int) pageable.getOffset()); // Dónde empieza (offset)
        typedQuery.setMaxResults(pageable.getPageSize());      // Cuántos trae (limit)

        List<PropertyEntity> content = typedQuery.getResultList();

        // ------------------------------------------------------------
        // PASO 4: RETORNAR LA PÁGINA
        // ------------------------------------------------------------
        return new PageImpl<>(content, pageable, totalElements);
    }

    /**
     * Método helper que centraliza la lógica de los WHERE y GROUP BY
     * para no tener que escribirla dos veces (una para count y otra para data).
     */
    private void applyFilters(
            CriteriaBuilder cb,
            CriteriaQuery<?> cq,
            Root<PropertyEntity> root,
            OperationTypeEntity operationTypeEntity,
            PropertyTypeEntity propertyTypeEntity,
            ZoneEntity zone,
            List<AmenityEntity> amenityEntities,
            Double minPrice,
            Double maxPrice,
            Integer rooms
    ) {
        List<Predicate> predicates = new ArrayList<>();

        // --- Filtros Simples ---
        if (minPrice != null && minPrice > 0) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("price").as(Double.class), minPrice));
        }

        if (maxPrice != null && maxPrice > 0) {
            predicates.add(cb.lessThanOrEqualTo(root.get("price").as(Double.class), maxPrice));
        }

        if (rooms != null && rooms > 0) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("rooms").as(Integer.class), rooms));
        }

        if (propertyTypeEntity != null && hasText(propertyTypeEntity.getTypeName())) {
            predicates.add(cb.equal(root.get("propertyType").get("typeName"), propertyTypeEntity.getTypeName()));
        }

        if (zone != null && hasText(zone.getZoneName())) {
            predicates.add(cb.equal(root.get("zone").get("zoneName"), zone.getZoneName()));
        }

        if (operationTypeEntity != null && hasText(operationTypeEntity.getOperationName())) {
            predicates.add(cb.equal(root.get("operationType").get("operationName"), operationTypeEntity.getOperationName()));
        }

        // --- Lógica de Amenities (Complex) ---
        boolean useAmenitiesGroup = false;
        Join<PropertyEntity, AmenityEntity> joinAmenity = null;

        if (amenityEntities != null && !amenityEntities.isEmpty()
                && amenityEntities.get(0) != null
                && hasText(amenityEntities.get(0).getAmenityName())) {

            joinAmenity = root.join("amenitiesList", JoinType.INNER);
            predicates.add(joinAmenity.in(amenityEntities));

            if (amenityEntities.size() > 1) {
                useAmenitiesGroup = true;
            }
        }

        // --- Aplicar WHERE ---
        if (!predicates.isEmpty()) {
            cq.where(cb.and(predicates.toArray(new Predicate[0])));
        }

        // --- Aplicar GROUP BY / HAVING (Solo si es necesario por amenities) ---
        if (useAmenitiesGroup) {
            cq.groupBy(root.get("id"));
            cq.having(cb.equal(cb.countDistinct(joinAmenity.get("id")), (long) amenityEntities.size()));
        }
    }

    // Pequeño helper para validar strings nulos/vacíos
    private boolean hasText(String str) {
        return str != null && !str.trim().isEmpty();
    }
}