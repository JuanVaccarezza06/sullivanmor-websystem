package com.sullivan.agency.sullivan_api_service.models.entity.inquiries;

import com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.GeneralInquiryDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.MotiveDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.StateDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.abstracts.Contact;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@SuperBuilder
@Table(name = "tbl_general_inquiries")
@AttributeOverrides({
        @AttributeOverride(name = "id",             column = @Column(name = "general_inquiry_id")),
        @AttributeOverride(name = "createAt",           column = @Column(name = "create_at"         ,nullable = false)),
        @AttributeOverride(name = "description",    column = @Column(name = "general_inquiry_description", nullable = false)),
        @AttributeOverride(name = "state",          column = @Column(name = "general_inquiry_state",       nullable = false)),
        @AttributeOverride(name = "active",         column = @Column(name = "general_inquiry_active",        nullable = false))
})
public class GeneralInquiryEntity extends Contact {

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "motive", nullable = false)
    private MotiveEntity motive;

    public GeneralInquiryDTO toDTO(){
        return GeneralInquiryDTO.builder()
                .id(getId())
                .createAt(this.getCreateAt())
                .description(this.getDescription())
                .stateDTO(StateDTO.builder()
                        .stateName(this.getState().getStateName())
                        .build())
                .userDTO(this.getContact().toDTO())
                .motiveDTO(
                        MotiveDTO.builder()
                                .motiveName(motive.getMotiveName())
                                .build()
                )
                .build();
    }

}
