package com.sullivan.agency.sullivan_api_service.services.inquiries;

import com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions.NotCoincidenceException;
import com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.StateDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.inquiries.StateEntity;
import com.sullivan.agency.sullivan_api_service.repositories.inquiries.StateRepository;
import jakarta.validation.constraints.NotEmpty;
import org.hibernate.validator.constraints.Length;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class StateService {

    @Autowired
    private StateRepository stateRepository;

    @Transactional(rollbackFor = Exception.class)
    public StateEntity findOrSave(StateDTO stateDTO) {

        Optional<StateEntity> opt = stateRepository.findByStateName(stateDTO.getStateName());

        return opt.orElseGet(() -> stateRepository.save(
                StateEntity.builder()
                        .stateName(
                                stateDTO.getStateName()
                        ).build()
        ));

    }

    /**
     * Recupera todos los estados existentes en la base de datos.
     * Ideal para llenar dropdowns o filtros.
     */
    @Transactional(readOnly = true) // <--- Optimización de lectura
    public List<StateEntity> findAll() {
        List<StateEntity> stateEntities = stateRepository.findAll();
        if (stateEntities.isEmpty()) throw new NotCoincidenceException("There is no states in de DB.");
        return stateEntities;
    }

    @Transactional(readOnly = true) // <--- OPTIMIZACIÓN SENIOR
    public StateEntity findByName(String stateName) {
        return stateRepository.findByStateName(stateName)
                .orElseThrow(() -> new NotCoincidenceException("State not found with name: " + stateName));
    }
}
