package com.sullivan.agency.sullivan_api_service.services.properties;

import com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions.NotCoincidenceException;
import com.sullivan.agency.sullivan_api_service.models.dtos.persons.owners.OwnerDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.properties.AmenityDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.actor.OwnerEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.AmenityEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.PropertyEntity;
import com.sullivan.agency.sullivan_api_service.repositories.properties.AmenityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AmenityService {

    @Autowired
    private AmenityRepository amenityRepository;

    @Transactional(rollbackFor = Exception.class)
    public List<AmenityEntity> saveAll(List<AmenityDTO> dtos) {
        return dtos.stream()
                .map(dto -> amenityRepository
                        .findByAmenityNameIgnoreCase(dto.getAmenityName())
                        .orElseGet(() ->
                                amenityRepository.save(
                                        AmenityEntity.builder()
                                                .id(null)
                                                .amenityName(dto.getAmenityName())
                                                .isFeatured(dto.getIsFeatured())
                                                .build()
                                )
                        )
                )
                .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public List<AmenityEntity> saveAllEntities(List<AmenityEntity> entities) {
        if (entities == null || entities.isEmpty()) return new ArrayList<>();
        else return amenityRepository.saveAll(entities);
    }

    @Transactional(rollbackFor = Exception.class)
    public AmenityEntity save(AmenityDTO dto) {
        // 1. Normalización básica (Trim) para evitar " Piscina" vs "Piscina"
        String nameToSearch = dto.getAmenityName().trim();

        // 2. Búsqueda Insensitive (Resuelve tu problema de Java vs MySQL)
        return amenityRepository.findByAmenityNameIgnoreCase(nameToSearch)
                .orElseGet(() -> createNewSafely(nameToSearch, dto.getIsFeatured()));
    }

    // Método auxiliar para manejar la excepción de concurrencia
    private AmenityEntity createNewSafely(String name, Boolean isFeatured) {
        try {
            // Intentamos guardar
            return amenityRepository.save(
                    AmenityEntity.builder()
                            .amenityName(name) // Podrías forzar .toUpperCase() aquí si quieres estandarizar visualmente
                            .isFeatured(isFeatured)
                            .build()
            );
        } catch (DataIntegrityViolationException e) {
            // 3. LA RED DE SEGURIDAD:
            // Si llegamos aquí, es porque MySQL lanzó el error de duplicado
            // (por collation o porque alguien la creó milisegundos antes).
            // En lugar de explotar, devolvemos la que ya existe.
            return amenityRepository.findByAmenityNameIgnoreCase(name)
                    .orElseThrow(() -> new RuntimeException("Error crítico de integridad en Amenities"));
        }
    }

    public List<AmenityEntity> findAll() {
        List<AmenityEntity> list = amenityRepository.findAll();
        if (list.isEmpty()) throw new NullPointerException("There is no amenities in data base.");
        return list;
    }

    public List<AmenityEntity> findThoseByName(List<AmenityDTO> list) {
        return list.stream()
                .map(value -> {
                            Optional<AmenityEntity> opt = amenityRepository.findByAmenityNameIgnoreCase(
                                    value.getAmenityName()
                            );
                            if (opt.isEmpty())
                                throw new NotCoincidenceException("There is no an coincidence with the amenity name " + value.getAmenityName());
                            return opt.get();
                        }
                ).toList();
    }

    public List<AmenityEntity> prepareAmenities(List<AmenityDTO> amenityDTOList, PropertyEntity property) {
        if (amenityDTOList == null || amenityDTOList.isEmpty()) return new ArrayList<>();

        // 1. Limpiamos los nombres que vienen del DTO (trim)
        List<String> dtoNames = amenityDTOList.stream()
                .map(dto -> dto.getAmenityName().trim())
                .toList();

        // 2. Buscamos en BD. Como SQL es "bueno" (Case Insensitive),
        // si buscas "Riego por Goteo" encontrará "Riego por goteo".
        List<AmenityEntity> existingAmenities = amenityRepository.findByAmenityNameIn(dtoNames);

        // 3. LA CLAVE: Creamos un Set de nombres NORMALIZADOS (Uppercase)
        // Esto nos sirve de "índice de búsqueda" insensible a mayúsculas.
        Set<String> existingNamesNormalized = existingAmenities.stream()
                .map(entity -> entity.getAmenityName().trim().toUpperCase())
                .collect(Collectors.toSet());

        // Inicializamos la lista final con los que YA encontramos en la BD
        List<AmenityEntity> finalList = new ArrayList<>(existingAmenities);

        // 4. Filtramos
        amenityDTOList.forEach(dto -> {
            String dtoNameClean = dto.getAmenityName().trim();
            String dtoNameNormalized = dtoNameClean.toUpperCase();

            // 5. Comparamos PERAS con PERAS (Mayúscula vs Mayúscula)
            // Si el Set contiene "RIEGO POR GOTEO", no importa si el DTO vino como "Riego por Goteo"
            if (!existingNamesNormalized.contains(dtoNameNormalized)) {

                AmenityEntity newAmenity = AmenityEntity.builder()
                        .amenityName(dtoNameClean) // Guardamos el nombre bonito original
                        .isFeatured(dto.getIsFeatured())
                        .build();

                finalList.add(newAmenity);

                // Agregamos al Set para evitar duplicados dentro del mismo JSON entrante
                existingNamesNormalized.add(dtoNameNormalized);
            }
        });

        return finalList;
    }

    @Transactional(rollbackFor = Exception.class)
    public AmenityEntity updateAmenity(AmenityDTO dto) {

        Optional<AmenityEntity> a = amenityRepository.findByAmenityNameIgnoreCase(dto.getAmenityName());
        if (a.isEmpty()) {
            return amenityRepository.save(
                    AmenityEntity.builder()
                            .id(null)
                            .amenityName(dto.getAmenityName())
                            .isFeatured(dto.getIsFeatured())
                            .build()
            );
        }
        AmenityEntity amenityEntity = a.get();
        amenityEntity.setAmenityName(dto.getAmenityName());
        amenityEntity.setIsFeatured(dto.getIsFeatured());
        return amenityEntity;
    }

    @Transactional(readOnly = true)
    public AmenityEntity findByName(String amenityName) {
        Optional<AmenityEntity> opt = amenityRepository.findByAmenityNameIgnoreCase(amenityName);
        opt.orElseThrow(() -> new NotCoincidenceException("The amenity with the name " + amenityName + " is not found"));

        return opt.get();
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<Map<String, String>> delete(Long id) {
        amenityRepository.deleteById(id);
        String msg = "The record with id " + id + " deleted successfully.";
        return ResponseEntity.ok(Collections.singletonMap("message", msg));
    }
}

