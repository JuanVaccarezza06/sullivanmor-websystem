package com.sullivan.agency.sullivan_api_service.models.entity.inquiries;

import com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.MotiveDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.StateDTO;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tbl_state")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String stateName;

    public StateDTO toDTO() {
        return StateDTO.builder()
                .stateName(this.getStateName())
                .build();
    }

}
