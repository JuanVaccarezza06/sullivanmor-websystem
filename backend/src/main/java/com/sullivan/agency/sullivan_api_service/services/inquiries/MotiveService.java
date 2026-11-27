package com.sullivan.agency.sullivan_api_service.services.inquiries;

import com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions.NotCoincidenceException;
import com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.MotiveDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.ZoneEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.inquiries.MotiveEntity;
import com.sullivan.agency.sullivan_api_service.repositories.inquiries.MotiveRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class MotiveService {

    @Autowired
    private MotiveRepository motiveRepository;

    @Transactional(rollbackFor = Exception.class)
    public MotiveEntity save(MotiveDTO motiveDTO) {

        Optional<MotiveEntity> opt = motiveRepository.findByMotiveName(motiveDTO.getMotiveName());

        if (opt.isEmpty()) {
            return motiveRepository.save(
                    MotiveEntity.builder()
                            .motiveName(
                                    motiveDTO.getMotiveName()
                            ).build()
            );
        }

        return opt.get();
    }

    @Transactional(readOnly = true)
    public List<MotiveEntity> findAll() {
        List<MotiveEntity> list = motiveRepository.findAll();
        if (list.isEmpty()) throw new NullPointerException("There is no motives entity in data base.");
        return list;
    }

    @Transactional(readOnly = true)
    public MotiveEntity findByName(String zoneName) {
        Optional<MotiveEntity> opt = motiveRepository.findByMotiveName(zoneName);
        opt.orElseThrow(() -> new NotCoincidenceException("The motive with the name " + zoneName + " was not found"));
        return opt.get();
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<Map<String, String>> delete(Long id) {
        motiveRepository.deleteById(id);
        String msg = "The record with id " + id + " deleted successfully.";
        return ResponseEntity.ok(Collections.singletonMap("message", msg));
    }
}
