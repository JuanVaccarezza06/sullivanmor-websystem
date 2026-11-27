package com.sullivan.agency.sullivan_api_service.controllers.inquiries;

import com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.GeneralInquiryDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.InquiryDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.inquiries.GeneralInquiryEntity;
import com.sullivan.agency.sullivan_api_service.services.inquiries.GeneralInquiryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/general-inquiry")
@Tag(name = "GeneralInquiries", description = "GeneralInquiry operations or Contact operations: a private endpoint accessible only by admins.")
public class GeneralInquiryControllerRest {

    @Autowired
    private GeneralInquiryService generalInquiryService;

    @PostMapping("/post")
    public ResponseEntity<GeneralInquiryDTO> save(
            @jakarta.validation.Valid @RequestBody com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.GeneralInquiryRequestDTO request
    ) {
        GeneralInquiryEntity generalInquiryEntity = generalInquiryService.save(request);
        return ResponseEntity.ok().body(generalInquiryEntity.toDTO());
    }

    @GetMapping("/search")
    public ResponseEntity<PagedModel<EntityModel<GeneralInquiryDTO>>> search(
            @RequestParam(required = false) String term,
            @RequestParam(required = false, defaultValue = "ALL") String state,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            PagedResourcesAssembler<GeneralInquiryDTO> assembler
    ) {
        Page<GeneralInquiryDTO> pageResult = generalInquiryService.search(term, state, page, size);

        // Usas tu método o mapper existente para envolver la respuesta
        return ResponseEntity.ok(assembler.toModel(pageResult));

    }

    @PutMapping("/{id}/state")
    public ResponseEntity<GeneralInquiryDTO> changeState(
            @PathVariable Long id,
            @RequestBody String newState) {
        // Necesitamos este método en el servicio también
        return ResponseEntity.ok(generalInquiryService.updateState(id, newState ));
    }

    @GetMapping("/find-by-id/{id}")
    public ResponseEntity<GeneralInquiryDTO> findById(
            @PathVariable Long id
    ) {
        GeneralInquiryDTO entity = generalInquiryService.findById(id);
        return ResponseEntity.ok(entity);
    }

    @GetMapping("/find-all")
    public ResponseEntity<List<GeneralInquiryDTO>> findAll() {
        List<GeneralInquiryDTO> list = generalInquiryService.findAll();
        return ResponseEntity.ok(list);
    }
}

