package com.sullivan.agency.sullivan_api_service.repositories.inquiries;

import com.sullivan.agency.sullivan_api_service.models.entity.inquiries.InquiryEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class InquirySearchRepository {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Busca inquiries por coincidencia en datos de contacto (User) o propiedad,
     * filtrando opcionalmente por estado.
     */
    public Page<InquiryEntity> searchByContactData(
            String searchTerm,   // Lo que escribe el usuario (email, nombre, tel...)
            String stateFilter,  // El estado seleccionado en el dropdown
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        // --------------------------------------------------------
        // 1. COUNT QUERY (Para calcular el total de páginas)
        // --------------------------------------------------------
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<InquiryEntity> countRoot = countQuery.from(InquiryEntity.class);

        // Aplicamos los filtros de búsqueda
        applySearchFilters(cb, countQuery, countRoot, searchTerm, stateFilter);

        countQuery.select(cb.count(countRoot));

        Long totalElements = entityManager.createQuery(countQuery).getSingleResult();

        if (totalElements == 0) {
            return Page.empty(pageable);
        }

        // --------------------------------------------------------
        // 2. DATA QUERY (Para traer los resultados)
        // --------------------------------------------------------
        CriteriaQuery<InquiryEntity> dataQuery = cb.createQuery(InquiryEntity.class);
        Root<InquiryEntity> dataRoot = dataQuery.from(InquiryEntity.class);

        // Aplicamos los mismos filtros
        applySearchFilters(cb, dataQuery, dataRoot, searchTerm, stateFilter);

        // Ordenamos por fecha (lo más nuevo primero es lo estándar en búsquedas)
        dataQuery.orderBy(cb.desc(dataRoot.get("createAt")));

        TypedQuery<InquiryEntity> typedQuery = entityManager.createQuery(dataQuery);
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());

        List<InquiryEntity> content = typedQuery.getResultList();

        return new PageImpl<>(content, pageable, totalElements);
    }

    private void applySearchFilters(
            CriteriaBuilder cb,
            CriteriaQuery<?> cq,
            Root<InquiryEntity> root,
            String searchTerm,
            String stateFilter
    ) {
        List<Predicate> predicates = new ArrayList<>();

        // Hacemos JOINS para acceder a los datos del Usuario y la Propiedad
        Path<Object> userJoin = root.get("contact"); // datos de contacto embebidos en la consulta
        Join<Object, Object> propertyJoin = root.join("property", JoinType.LEFT);
        Join<Object, Object> stateJoin = root.join("state", JoinType.LEFT);

        // --- Lógica "Omni-Search" (El usuario escribe algo y buscamos en todo) ---
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            String likePattern = "%" + searchTerm.toLowerCase() + "%";

            // Predicado OR: Coincide Nombre O Apellido O Email O Teléfono O Título Propiedad
            Predicate searchPredicate = cb.or(
                    cb.like(cb.lower(userJoin.get("firstName")), likePattern),
                    cb.like(cb.lower(userJoin.get("surname")), likePattern),
                    cb.like(cb.lower(userJoin.get("email")), likePattern),
                    cb.like(cb.lower(userJoin.get("numberPhone")), likePattern),
                    cb.like(cb.lower(propertyJoin.get("title")), likePattern)
            );
            predicates.add(searchPredicate);
        }

        // --- Filtro de Estado (Opcional) ---
        if (stateFilter != null && !stateFilter.trim().isEmpty() && !"ALL".equalsIgnoreCase(stateFilter)) {
            predicates.add(cb.equal(stateJoin.get("stateName"), stateFilter));
        }

        if (!predicates.isEmpty()) {
            cq.where(cb.and(predicates.toArray(new Predicate[0])));
        }
    }
}