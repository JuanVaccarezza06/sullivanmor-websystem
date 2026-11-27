package com.sullivan.agency.sullivan_api_service.services.properties;

import com.sullivan.agency.sullivan_api_service.models.dtos.geography.ZoneDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.properties.PropertyTypeDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.ZoneEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.OperationTypeEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.PropertyTypeEntity;
import com.sullivan.agency.sullivan_api_service.repositories.properties.PropertyTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PropertyTypeService{

    @Autowired
    private PropertyTypeRepository propertyTypeRepository;

    @Transactional(rollbackFor = Exception.class)
    public PropertyTypeEntity save(PropertyTypeDTO dto) {
        // Busca por type_name :contentReference[oaicite:11]{index=11}
        return propertyTypeRepository
                .findByTypeName(dto.getTypeName())
                .orElseGet(() ->
                        propertyTypeRepository.save(
                                PropertyTypeEntity.builder()
                                        .typeName(dto.getTypeName())
                                        .build()
                        )
                );
    }

    public List<PropertyTypeEntity> findAll(){
        List<PropertyTypeEntity> list = propertyTypeRepository.findAll();
        if(list.isEmpty()) throw new NullPointerException("There is no property types in data base.");
        return list;
    }

    public PropertyTypeEntity findThoseByName(String name) {
        Optional<PropertyTypeEntity> opt = propertyTypeRepository.findByTypeName(name);

        if (opt.isEmpty()) throw new NullPointerException("There is no an property type with this name:" + name);
        return opt.get();
    }
}

