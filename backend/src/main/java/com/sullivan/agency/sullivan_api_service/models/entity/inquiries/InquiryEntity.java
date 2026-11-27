package com.sullivan.agency.sullivan_api_service.models.entity.inquiries;

import com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.InquiryDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.StateDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.abstracts.Contact;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.PropertyEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;


@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@Table(
        name = "tbl_inquiries"
)
@AttributeOverrides({
        @AttributeOverride(name = "id",             column = @Column(name = "inquiry_id")),
        @AttributeOverride(name = "createAt",           column = @Column(name = "create_at"         ,nullable = false)),
        @AttributeOverride(name = "description",    column = @Column(name = "inquiry_description", nullable = false)),
        @AttributeOverride(name = "state",          column = @Column(name = "inquiry_state",       nullable = false)),
        @AttributeOverride(name = "active",         column = @Column(name = "inquiry_active",        nullable = false))
})
public class InquiryEntity extends Contact {

    @ManyToOne()
    @JoinColumn(name = "property_id")
    private PropertyEntity property;

    public InquiryDTO toDTO() {
        return InquiryDTO.builder()
                .id(this.getId())
                .createAt(this.getCreateAt())
                .description(this.getDescription())
                .state(StateDTO.builder()
                        .stateName(this.getState().getStateName())
                        .build())
                .propertyDTO(this.property.toDTO())
                .user(this.getContact().toDTO())
                .build();
    }
}
