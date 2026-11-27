package com.sullivan.agency.sullivan_api_service.services.actor;

import com.sullivan.agency.sullivan_api_service.models.dtos.persons.owners.OwnerDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.actor.OwnerEntity;
import com.sullivan.agency.sullivan_api_service.models.interfaces.*;
import com.sullivan.agency.sullivan_api_service.repositories.actors.OwnerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class OwnerService implements IServiceFindById<OwnerEntity>, IServiceSave<OwnerEntity, OwnerDTO>, IServiceDeleteById<String>, IServiceFindByEmail<OwnerEntity> {

    @Autowired
    private OwnerRepository ownerRepository;

    @Transactional(rollbackFor = Exception.class)
    public OwnerEntity save(OwnerDTO dto) {

        Optional<OwnerEntity> o = ownerRepository.findByEmail(dto.getEmail());
        if (o.isEmpty()) {
            return ownerRepository.save(
                    OwnerEntity.builder()
                            .id(null)
                            .firstName(dto.getFirstName())
                            .surname(dto.getSurname())
                            .email(dto.getEmail())
                            .numberPhone(dto.getNumberPhone())
                            .build()
            );
        }
        return o.get();
    }

    @Transactional(rollbackFor = Exception.class)
    public OwnerEntity updateOwner(OwnerDTO dto) {

        Optional<OwnerEntity> o = ownerRepository.findByEmail(dto.getEmail());
        if (o.isEmpty()) {
            return ownerRepository.save(
                    OwnerEntity.builder()
                            .id(null)
                            .firstName(dto.getFirstName())
                            .surname(dto.getSurname())
                            .email(dto.getEmail())
                            .numberPhone(dto.getNumberPhone())
                            .build()
            );
        }
        OwnerEntity owner = o.get();
        owner.setFirstName(dto.getFirstName());
        owner.setSurname(dto.getSurname());
        owner.setEmail(dto.getEmail());
        owner.setNumberPhone(dto.getNumberPhone());
        return owner;
    }

    @Transactional(readOnly = true)
    public OwnerEntity findByEmail(String email) {
        return ownerRepository
                .findByEmail(email)
                .orElseThrow(
                        NullPointerException::new
                );
    }

    @Transactional(readOnly = true)
    public OwnerEntity findById(Long id) {
        return ownerRepository
                .findById(id)
                .orElseThrow(
                        NullPointerException::new
                );
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<String> deleteById(Long id) {
        ownerRepository.deleteById(id);

        return ResponseEntity.status(HttpStatus.OK).body("The record with id " + id + " deleted successfully.");
    }
}

