package com.sullivan.agency.sullivan_api_service.services.inquiries;

import com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions.NotCoincidenceException;
import com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.GeneralInquiryDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.GeneralInquiryRequestDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.abstracts.ContactInfo;
import com.sullivan.agency.sullivan_api_service.models.entity.inquiries.GeneralInquiryEntity;
import com.sullivan.agency.sullivan_api_service.repositories.inquiries.GeneralInquiryRepository;
import com.sullivan.agency.sullivan_api_service.repositories.inquiries.GeneralInquirySearchRepository;
import com.sullivan.agency.sullivan_api_service.services.security.CurrentAccountService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GeneralInquiryService {

    private final GeneralInquiryRepository generalInquiryRepository;
    private final GeneralInquirySearchRepository searchRepository;
    private final StateService stateService;
    private final MotiveService motiveService;
    private final CurrentAccountService currentAccount;

    public GeneralInquiryService(GeneralInquiryRepository generalInquiryRepository,
                                 GeneralInquirySearchRepository searchRepository,
                                 StateService stateService,
                                 MotiveService motiveService,
                                 CurrentAccountService currentAccount) {
        this.generalInquiryRepository = generalInquiryRepository;
        this.searchRepository = searchRepository;
        this.stateService = stateService;
        this.motiveService = motiveService;
        this.currentAccount = currentAccount;
    }

    /** Mensaje publico de contacto. No crea ni toca cuentas ni motivos. */
    @Transactional(rollbackFor = Exception.class)
    public GeneralInquiryEntity save(GeneralInquiryRequestDTO request) {
        GeneralInquiryEntity entity = GeneralInquiryEntity.builder()
                .description(request.getDescription().trim())
                .state(stateService.findByName(InquiryService.INITIAL_STATE))
                .motive(motiveService.findByName(request.getMotiveName()))
                .contact(ContactInfo.from(request.getUser()))
                .account(currentAccount.find().orElse(null))
                .build();
        return generalInquiryRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public Page<GeneralInquiryDTO> search(String term, String state, int page, int size) {
        return searchRepository.searchGeneralInquiries(term, state, page, size).map(GeneralInquiryEntity::toDTO);
    }

    @Transactional(readOnly = true)
    public GeneralInquiryDTO findById(Long id) {
        return generalInquiryRepository.findById(id)
                .orElseThrow(() -> new NotCoincidenceException("General inquiry not found"))
                .toDTO();
    }

    @Transactional(readOnly = true)
    public List<GeneralInquiryDTO> findAll() {
        return generalInquiryRepository.findAll().stream().map(GeneralInquiryEntity::toDTO).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<String> deleteById(Long id) {
        generalInquiryRepository.deleteById(id);
        return ResponseEntity.status(HttpStatus.OK).body("The record with id " + id + " deleted successfully.");
    }

    @Transactional
    public GeneralInquiryDTO updateState(Long id, String newState) {
        GeneralInquiryEntity entity = generalInquiryRepository.findById(id)
                .orElseThrow(() -> new NotCoincidenceException("General inquiry not found"));
        entity.setState(stateService.findByName(newState));
        return generalInquiryRepository.save(entity).toDTO();
    }
}
