package com.sullivan.agency.sullivan_api_service.models.entity.properties;

import com.sullivan.agency.sullivan_api_service.models.dtos.properties.ImageDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.properties.OperationTypeDTO;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tbl_image")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String url;

    @Column(nullable = false)
    private Boolean isPrimary = false;

    @Column(nullable = false)
    private Integer position = 0;

    @ManyToOne
    @JoinColumn(name = "property_id")
    private PropertyEntity property;

    public ImageDTO toDTO() {
        return ImageDTO
                .builder()
                .name(this.name)
                .url(this.url)
                .isPrimary(this.isPrimary)
                .position(this.position)
                .build();
    }
}
