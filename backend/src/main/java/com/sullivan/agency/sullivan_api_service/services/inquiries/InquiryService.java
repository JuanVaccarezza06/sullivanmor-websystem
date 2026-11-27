package com.sullivan.agency.sullivan_api_service.services.inquiries;

import com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions.NotCoincidenceException;
import com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.InquiryDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.InquiryRequestDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.StateDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.abstracts.ContactInfo;
import com.sullivan.agency.sullivan_api_service.models.entity.inquiries.InquiryEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.inquiries.StateEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.PropertyEntity;
import com.sullivan.agency.sullivan_api_service.repositories.inquiries.InquiryRepository;
import com.sullivan.agency.sullivan_api_service.repositories.inquiries.InquirySearchRepository;
import com.sullivan.agency.sullivan_api_service.services.properties.PropertyService;
import com.sullivan.agency.sullivan_api_service.services.security.CurrentAccountService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InquiryService {

    /** Estado con el que nace toda consulta. Lo decide el backend, no el cliente. */
    public static final String INITIAL_STATE = "PENDIENTE";

    private final InquiryRepository inquiryRepository;
    private final InquirySearchRepository inquirySearchRepository;
    private final StateService stateService;
    private final PropertyService propertyService;
    private final CurrentAccountService currentAccount;

    public InquiryService(InquiryRepository inquiryRepository,
                          InquirySearchRepository inquirySearchRepository,
                          StateService stateService,
                          PropertyService propertyService,
                          CurrentAccountService currentAccount) {
        this.inquiryRepository = inquiryRepository;
        this.inquirySearchRepository = inquirySearchRepository;
        this.stateService = stateService;
        this.propertyService = propertyService;
        this.currentAccount = currentAccount;
    }

    /** Consulta publica sobre una propiedad. No crea ni toca cuentas. */
    @Transactional(rollbackFor = Exception.class)
    public InquiryEntity save(InquiryRequestDTO request) {
        PropertyEntity property = propertyService.findById(request.getPropertyId());

        InquiryEntity inquiry = InquiryEntity.builder()
                .createAt(LocalDateTime.now())
                .state(stateService.findByName(INITIAL_STATE))
                .description(request.getDescription().trim())
                .property(property)
                .contact(ContactInfo.from(request.getUser()))
                .account(currentAccount.find().orElse(null))
                .build();
        return inquiryRepository.save(inquiry);
    }

    @Transactional(readOnly = true)
    public InquiryEntity findById(Long id) {
        return inquiryRepository.findById(id)
                .orElseThrow(() -> new NotCoincidenceException("Inquiry not found"));
    }

    @Transactional(readOnly = true)
    public Page<InquiryEntity> findAllPageables(Pageable pageable) {
        // Sin consultas devuelve una pagina vacia (200), no un error.
        return inquiryRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<InquiryDTO> searchInquiries(String query, String state, int page, int size) {
        return inquirySearchRepository.searchByContactData(query, state, page, size).map(InquiryEntity::toDTO);
    }

    @Transactional(rollbackFor = Exception.class)
    public InquiryEntity putState(StateDTO stateDTO, Long id) {
        if (stateDTO == null || stateDTO.getStateName() == null || stateDTO.getStateName().isBlank()) {
            throw new IllegalArgumentException("State name cannot be empty");
        }
        InquiryEntity inquiry = findById(id);
        inquiry.setState(stateService.findByName(stateDTO.getStateName()));
        return inquiry;
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<String> deleteById(Long id) {
        inquiryRepository.deleteById(id);
        return ResponseEntity.status(HttpStatus.OK).body("The record with id " + id + " deleted successfully.");
    }

    /** Carga masiva (solo admin): importa consultas historicas con su estado. */
    @Transactional(rollbackFor = Exception.class)
    public List<InquiryEntity> saveAll(List<InquiryDTO> inquiryDTOS) {
        List<InquiryEntity> entities = inquiryDTOS.stream().<InquiryEntity>map(dto -> {
            PropertyEntity property = propertyService.findById(dto.getPropertyDTO().getId());
            StateEntity state = stateService.findByName(dto.getState().getStateName());
            return InquiryEntity.builder()
                    .createAt(dto.getCreateAt() != null ? dto.getCreateAt() : LocalDateTime.now())
                    .contact(ContactInfo.from(dto.getUser()))
                    .description(dto.getDescription())
                    .property(property)
                    .state(state)
                    .build();
        }).toList();
        return inquiryRepository.saveAll(entities);
    }
}
