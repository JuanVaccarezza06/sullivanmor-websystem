package com.sullivan.agency.sullivan_api_service.models.entity.properties;

import com.sullivan.agency.sullivan_api_service.models.dtos.properties.OperationTypeDTO;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "tbl_property_operation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OperationTypeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String operationName;

    @OneToMany(
            mappedBy = "operationType"
    )
    private Set<PropertyEntity> properties = new HashSet<>();

    public OperationTypeDTO toDTO() {
        return OperationTypeDTO
                .builder()
                .operationName(operationName)
                .build();
    }
}
