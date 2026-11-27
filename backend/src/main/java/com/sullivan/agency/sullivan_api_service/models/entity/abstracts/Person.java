package com.sullivan.agency.sullivan_api_service.models.entity.abstracts;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDate;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder 
@MappedSuperclass
public abstract class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String surname;

    @Column(
            nullable = false,
            unique = true
    )
    private String email;

    @Column(
            nullable = false,
            unique = true
    )
    private String numberPhone;

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private LocalDate createAt = LocalDate.now();

    private Boolean active;

    @PrePersist
    private void getOnActive(){ if(this.active == null) this.active = true;}

}
