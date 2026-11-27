package com.sullivan.agency.sullivan_api_service.models.entity.actor;

import com.sullivan.agency.sullivan_api_service.models.dtos.persons.owners.OwnerDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.PropertyEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.abstracts.Person;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.List;

@Entity
@Getter
@Setter
@ToString(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@Table(
        name = "tbl_owner"
)
@AttributeOverrides({
        @AttributeOverride(name = "id", column = @Column(name = "owner_id")),
        @AttributeOverride(name = "firstName", column = @Column(name = "owner_first_name")),
        @AttributeOverride(name = "surname", column = @Column(name = "owner_surname")),
        @AttributeOverride(name = "email", column = @Column(name = "owner_email", nullable = false, unique = true)),
        @AttributeOverride(name = "active", column = @Column(name = "owner_active", nullable = false)),
        @AttributeOverride(name = "createAt", column = @Column(name = "create_at", nullable = false)),
        @AttributeOverride(name = "numberPhone", column = @Column(name = "owner_phone", nullable = false, unique = true))
})
public class OwnerEntity extends Person {

    @OneToMany(
            mappedBy = "owner",
            fetch = FetchType.EAGER)
    private List<PropertyEntity> propertyOwnerList;

    public OwnerDTO toDTO() {
        return OwnerDTO
                .builder()
                .firstName(getFirstName())
                .surname(getSurname())
                .email(getEmail())
                .numberPhone(getNumberPhone())
                .build();
    }

    public void addProperty(PropertyEntity p) {
        if (p != null) propertyOwnerList.add(p);
        else throw new NullPointerException("Can not add an owner property if it's null.");
    }
}
