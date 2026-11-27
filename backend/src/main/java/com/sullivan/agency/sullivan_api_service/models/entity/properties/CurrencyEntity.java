package com.sullivan.agency.sullivan_api_service.models.entity.properties;

import com.sullivan.agency.sullivan_api_service.models.dtos.properties.CurrencyDTO;
import lombok.*;
import org.hibernate.annotations.Immutable;
import jakarta.persistence.*;

@Entity
@Table(name = "tbl_currency")
@Immutable // Bloquea cualquier intento de UPDATE o DELETE desde JPA
@Builder
@Getter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CurrencyEntity {

    @Id
    @Column(name = "iso_code", updatable = false, nullable = false, length = 3)
    private String isoCode;

    @Column(name = "symbol", updatable = false, nullable = false, length = 5)
    private String symbol;

    @Column(name = "name", updatable = false, nullable = false, length = 50)
    private String name;

    public CurrencyDTO toDTO() {
        return new CurrencyDTO(this.isoCode, this.symbol, this.name);
    }

}