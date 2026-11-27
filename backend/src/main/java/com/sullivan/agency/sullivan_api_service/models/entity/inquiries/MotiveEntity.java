package com.sullivan.agency.sullivan_api_service.models.entity.inquiries;

import com.sullivan.agency.sullivan_api_service.models.dtos.inquiries.MotiveDTO;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tbl_motive")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MotiveEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String motiveName;


    public MotiveDTO toDTO() {
        return MotiveDTO.builder()
                .motiveName(this.getMotiveName())
                .build();
    }
}
