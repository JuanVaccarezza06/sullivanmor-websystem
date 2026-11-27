package com.sullivan.agency.sullivan_api_service.repositories.inquiries;

import com.sullivan.agency.sullivan_api_service.models.entity.inquiries.GeneralInquiryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GeneralInquiryRepository extends JpaRepository<GeneralInquiryEntity, Long> {

    Optional<GeneralInquiryEntity> findById(Long aLong);

    List<GeneralInquiryEntity> findAll();

    /** Al borrar una cuenta, sus consultas se conservan sin el vinculo. */
    @Modifying
    @Query("UPDATE GeneralInquiryEntity g SET g.account = null WHERE g.account.id = :userId")
    int unlinkAccount(@Param("userId") Long userId);
}
