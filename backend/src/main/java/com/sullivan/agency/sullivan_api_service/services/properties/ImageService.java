package com.sullivan.agency.sullivan_api_service.services.properties;

import com.sullivan.agency.sullivan_api_service.models.dtos.properties.ImageDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.ImageEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.PropertyEntity;
import com.sullivan.agency.sullivan_api_service.repositories.properties.ImageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ImageService {

    @Autowired
    private ImageRepository imageRepository;

    @Transactional(rollbackFor = Exception.class)
    public List<ImageEntity> prepareImages(List<ImageDTO> images, PropertyEntity property) {
        if (images == null || images.isEmpty()) return new ArrayList<>();

        List<ImageEntity> finalList = new ArrayList<>();

        List<String> urlsToSearch = images.stream()
                .map(ImageDTO::getUrl)
                .toList();

        List<ImageEntity> existingImages = imageRepository.findByUrlIn(urlsToSearch);

        Map<String, ImageEntity> existingMap = existingImages.stream()
                .collect(Collectors.toMap(ImageEntity::getUrl, img -> img));

        images.forEach(dto -> {
            ImageEntity imgProcessing;

            if (existingMap.containsKey(dto.getUrl())) {
                imgProcessing = existingMap.get(dto.getUrl());
            } else {
                imgProcessing = new ImageEntity();
                imgProcessing.setUrl(dto.getUrl());
            }

            imgProcessing.setName(dto.getName());

            // --- AQUÍ ESTÁ EL CAMBIO ---
            // Asignamos los nuevos valores que vienen del DTO
            imgProcessing.setIsPrimary(dto.getIsPrimary()); // <--- NUEVO
            imgProcessing.setPosition(dto.getPosition());   // <--- NUEVO
            // ---------------------------

            imgProcessing.setProperty(property);

            finalList.add(imgProcessing);
        });

        return finalList;
    }

    @Transactional(rollbackFor = Exception.class)
    public void syncImages(List<ImageDTO> incomingDTOs, List<ImageEntity> currentImages, PropertyEntity parent) {
        if (incomingDTOs == null) incomingDTOs = new ArrayList<>();

        // 1. DELETE
        List<String> incomingUrls = incomingDTOs.stream().map(ImageDTO::getUrl).toList();
        currentImages.removeIf(img -> !incomingUrls.contains(img.getUrl()));

        // 2. UPDATE & INSERT
        for (ImageDTO dto : incomingDTOs) {
            Optional<ImageEntity> existing = currentImages.stream()
                    .filter(img -> img.getUrl().equals(dto.getUrl()))
                    .findFirst();

            if (existing.isPresent()) {
                // ACTUALIZAR (UPDATE)
                ImageEntity img = existing.get();
                img.setName(dto.getName());

                // --- AQUÍ ESTÁ EL CAMBIO ---
                // Si cambiaron el orden o la portada en el front, actualizamos aquí
                img.setIsPrimary(dto.getIsPrimary()); // <--- NUEVO
                img.setPosition(dto.getPosition());   // <--- NUEVO
                // ---------------------------

            } else {
                // INSERTAR (CREATE)
                ImageEntity newImg = ImageEntity.builder()
                        .name(dto.getName())
                        .url(dto.getUrl())
                        .property(parent)
                        // --- AQUÍ ESTÁ EL CAMBIO ---
                        .isPrimary(dto.getIsPrimary()) // <--- NUEVO
                        .position(dto.getPosition())   // <--- NUEVO
                        // ---------------------------
                        .build();
                currentImages.add(newImg);
            }
        }
    }
}
