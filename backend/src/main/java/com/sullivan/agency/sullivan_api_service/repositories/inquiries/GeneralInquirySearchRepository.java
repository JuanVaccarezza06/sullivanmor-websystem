package com.sullivan.agency.sullivan_api_service.repositories.inquiries;

import com.sullivan.agency.sullivan_api_service.models.entity.inquiries.GeneralInquiryEntity;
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
public class GeneralInquirySearchRepository {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Busca General Inquiries por Omni-Search (Contacto o Motivo)
     * y filtra por estado.
     * Estructura IDÉNTICA a InquirySearchRepository.
     */
    public Page<GeneralInquiryEntity> searchGeneralInquiries(
            String searchTerm,
            String stateFilter,
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        // --------------------------------------------------------
        // 1. COUNT QUERY
        // --------------------------------------------------------
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<GeneralInquiryEntity> countRoot = countQuery.from(GeneralInquiryEntity.class);

        // Aplicamos los filtros
        applySearchFilters(cb, countQuery, countRoot, searchTerm, stateFilter);

        countQuery.select(cb.count(countRoot));

        Long totalElements = entityManager.createQuery(countQuery).getSingleResult();

        if (totalElements == 0) {
            return Page.empty(pageable);
        }

        // --------------------------------------------------------
        // 2. DATA QUERY
        // --------------------------------------------------------
        CriteriaQuery<GeneralInquiryEntity> dataQuery = cb.createQuery(GeneralInquiryEntity.class);
        Root<GeneralInquiryEntity> dataRoot = dataQuery.from(GeneralInquiryEntity.class);

        // Aplicamos los mismos filtros
        applySearchFilters(cb, dataQuery, dataRoot, searchTerm, stateFilter);

        // Ordenamos por fecha
        // NOTA: Asegúrate 100% que en GeneralInquiryEntity el campo Java se llame "createAt"
        dataQuery.orderBy(cb.desc(dataRoot.get("createAt")));

        TypedQuery<GeneralInquiryEntity> typedQuery = entityManager.createQuery(dataQuery);
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());

        List<GeneralInquiryEntity> content = typedQuery.getResultList();

        return new PageImpl<>(content, pageable, totalElements);
    }

    private void applySearchFilters(
            CriteriaBuilder cb,
            CriteriaQuery<?> cq,
            Root<GeneralInquiryEntity> root,
            String searchTerm,
            String stateFilter
    ) {
        List<Predicate> mainPredicates = new ArrayList<>();

        Path<Object> userJoin = root.get("contact"); // datos de contacto embebidos en la consulta
        // Join<Object, Object> motiveJoin = root.join("motive", JoinType.LEFT); // Descomenta si usas búsqueda por nombre de motivo
        Join<Object, Object> stateJoin = root.join("state", JoinType.LEFT);

        // --- 1. Lógica Omni-Search Inteligente (Split Words) ---
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {

            // Dividimos lo que escribe el usuario por espacios
            String[] words = searchTerm.trim().split("\\s+");

            // Lista para obligar a que CADA palabra aparezca en ALGÚN lado
            List<Predicate> wordPredicates = new ArrayList<>();

            for (String word : words) {
                String likePattern = "%" + word.toLowerCase() + "%";

                // Para esta palabra "X", ¿dónde puede estar?
                Predicate matchOneWord = cb.or(
                        cb.like(cb.lower(userJoin.get("firstName")), likePattern),
                        cb.like(cb.lower(userJoin.get("surname")), likePattern),
                        cb.like(cb.lower(userJoin.get("email")), likePattern),
                        cb.like(cb.lower(userJoin.get("numberPhone")), likePattern),
                        cb.like(cb.lower(root.get("description")), likePattern)
                );

                // Agregamos la condición de esa palabra a la lista
                wordPredicates.add(matchOneWord);
            }

            // El truco: Usamos AND para unir las palabras.
            // (Debe tener "Juan" EN ALGÚN LADO) Y (Debe tener "Pérez" EN ALGÚN LADO)
            mainPredicates.add(cb.and(wordPredicates.toArray(new Predicate[0])));
        }

        // --- 2. Filtro de Estado ---
        if (stateFilter != null && !stateFilter.trim().isEmpty() && !"ALL".equalsIgnoreCase(stateFilter)) {
            mainPredicates.add(cb.equal(stateJoin.get("stateName"), stateFilter));
        }

        if (!mainPredicates.isEmpty()) {
            cq.where(cb.and(mainPredicates.toArray(new Predicate[0])));
        }
    }
}