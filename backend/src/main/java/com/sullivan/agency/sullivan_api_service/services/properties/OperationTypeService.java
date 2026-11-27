package com.sullivan.agency.sullivan_api_service.services.properties;

import com.sullivan.agency.sullivan_api_service.models.dtos.geography.ZoneDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.properties.OperationTypeDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.properties.PropertyTypeDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.OperationTypeEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.PropertyTypeEntity;
import com.sullivan.agency.sullivan_api_service.repositories.properties.OperationTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class OperationTypeService {

    @Autowired
    private OperationTypeRepository operationTypeRepository;

    @Transactional(rollbackFor = Exception.class)
    public OperationTypeEntity save(OperationTypeDTO dto) {
        // Busca por operation_name :contentReference[oaicite:10]{index=10}
        return operationTypeRepository
                .findByOperationName(dto.getOperationName())
                .orElseGet(() ->
                        operationTypeRepository.save(
                                OperationTypeEntity.builder()
                                        .operationName(dto.getOperationName())
                                        .build()
                        )
                );
    }

    public List<OperationTypeEntity> findAll() {
        List<OperationTypeEntity> list = operationTypeRepository.findAll();
        if (list.isEmpty()) throw new NullPointerException("There is no operation types in data base.");
        return list;
    }

    public OperationTypeEntity findThoseByName(String name) {
        Optional<OperationTypeEntity> opt = operationTypeRepository.findByOperationName(name);

        if (opt.isEmpty()) throw new NullPointerException("There is no an operation type with this name." + name);
        return opt.get();
    }
}

