package com.sullivan.agency.sullivan_api_service.services.geography;

import com.sullivan.agency.sullivan_api_service.models.dtos.geography.AddressDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.AddressEntity;
import com.sullivan.agency.sullivan_api_service.repositories.geography.AddressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AddressService {

    @Autowired
    private AddressRepository addressRepository;

    @Transactional(rollbackFor = Exception.class)
    public AddressEntity save(AddressDTO dto) {
        // Busca por mainStreet, secondaryStreet y numbering :contentReference[oaicite:12]{index=12} :contentReference[oaicite:13]{index=13}
        return addressRepository
                .findByMainStreetAndSecondaryStreetAndNumbering(
                        dto.getMainStreet(),
                        dto.getSecondaryStreet(),
                        dto.getNumbering()
                )
                .orElseGet(() ->
                        addressRepository.save(
                                AddressEntity.builder()
                                        .mainStreet(dto.getMainStreet())
                                        .secondaryStreet(dto.getSecondaryStreet())
                                        .numbering(dto.getNumbering())
                                        .build()
                        )
                );
    }
}
