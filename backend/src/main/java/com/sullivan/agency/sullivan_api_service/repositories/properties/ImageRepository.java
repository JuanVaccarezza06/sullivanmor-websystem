package com.sullivan.agency.sullivan_api_service.repositories.properties;

import com.sullivan.agency.sullivan_api_service.models.entity.properties.ImageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ImageRepository extends JpaRepository<ImageEntity,Long> {

    Optional<ImageEntity> findByUrl(String url);

    List<ImageEntity> findByUrlIn(List<String> urlsToSearch);
}
