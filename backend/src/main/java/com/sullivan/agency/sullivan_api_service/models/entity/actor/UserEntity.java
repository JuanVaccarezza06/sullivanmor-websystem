package com.sullivan.agency.sullivan_api_service.models.entity.actor;

import com.sullivan.agency.sullivan_api_service.models.dtos.persons.users.UserDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.persons.users.UserFullDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.security.CredentialEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.abstracts.Person;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Getter
@Setter
@ToString(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@Table(
        name = "tbl_users"
)
@AttributeOverrides({
        @AttributeOverride(name = "id",           column = @Column(name = "user_id")),
        @AttributeOverride(name = "firstName",   column = @Column(name = "user_first_name")),
        @AttributeOverride(name = "surname",      column = @Column(name = "user_surname")),
        @AttributeOverride(name = "email",        column = @Column(name = "user_email",      nullable = false, unique = true)),
        @AttributeOverride(name = "active",       column = @Column(name = "user_active",        nullable = false)),
        @AttributeOverride(name = "createAt",       column = @Column(name = "create_at",        nullable = false)),
        @AttributeOverride(name = "numberPhone",  column = @Column(name = "user_phone",      nullable = false, unique = true))
})
public class UserEntity extends Person {

    // tbl_users es solo para cuentas registradas: toda fila tiene credencial.
    // Las consultas ya no cuelgan de aca (guardan sus propios datos de contacto),
    // asi que borrar una cuenta no borra el historial de consultas.
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "credential_id",unique = true,nullable = true)
    private CredentialEntity credential;

    public UserDTO toDTO(){
        return UserDTO
                .builder()
                .firstName(getFirstName())
                .surname(getSurname())
                .email(getEmail())
                .numberPhone(getNumberPhone())
                .createAt(getCreateAt() != null ? getCreateAt() : null   )
                .build();
    }

    public UserFullDTO toFullDto(){
        return UserFullDTO
                .builder()
                .id(getId())
                .firstName(getFirstName())
                .surname(getSurname())
                .email(getEmail())
                .numberPhone(getNumberPhone())
                .username(this.credential.getUsername())
                .createAt(getCreateAt())
                .build();
    }
}
