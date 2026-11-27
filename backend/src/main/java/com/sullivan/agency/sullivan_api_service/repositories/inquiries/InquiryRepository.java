package com.sullivan.agency.sullivan_api_service.repositories.inquiries;

import com.sullivan.agency.sullivan_api_service.models.entity.inquiries.InquiryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface InquiryRepository extends JpaRepository<InquiryEntity, Long> {

    Optional<InquiryEntity> findById(Long aLong);

    Page<InquiryEntity> findAll(Pageable pageable);

    long count();

    @Query("""
                SELECT i FROM InquiryEntity i
                LEFT JOIN FETCH i.property
                ORDER BY i.createAt DESC
            """)
    List<InquiryEntity> findRecentInquiriesWithDetails(Pageable pageable);

    long countByCreateAtBetween(LocalDateTime start, LocalDateTime end);

    /** Al borrar una cuenta, sus consultas se conservan sin el vinculo. */
    @Modifying
    @Query("UPDATE InquiryEntity i SET i.account = null WHERE i.account.id = :userId")
    int unlinkAccount(@Param("userId") Long userId);
}
