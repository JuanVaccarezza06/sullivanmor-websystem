package com.sullivan.agency.sullivan_api_service.repositories.actors;

import com.sullivan.agency.sullivan_api_service.models.dtos.persons.users.UserFullDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.actor.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    long count();

    Optional<UserEntity> findByEmail(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByNumberPhone(String numberPhone);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByNumberPhoneAndIdNot(String numberPhone, Long id);

    Optional<UserEntity> findById(Long aLong);

    List<UserEntity> findAll();

    /**
     * Find by the credential of user by username, and retrieve the user. It's like join.
     *
     * <p>From the userEntity table, realice a join to credentialEntity, and if the user was found by the username,
     * retrieve the user.
     * This method mustn't be in this repository, but for dependencies of some users, we have
     * a findByUsername</p>
     *
     * @return Optional of userEntity
     */
    Optional<UserEntity> findByCredentialUsername(String username);

    Optional<UserEntity> findByNumberPhone(String phone);

    // Método mágico de Spring Data
    // Si tu campo se llama 'registerDate', cambia el nombre a countByRegisterDateBetween
    long countByCreateAtBetween(LocalDate   start, LocalDate end);

    @Query(value = """
        SELECT new com.sullivan.agency.sullivan_api_service.models.dtos.persons.users.UserFullDTO(
            u.id,
            u.firstName,
            u.surname,
            u.email,
            u.numberPhone,
            u.createAt,       
            u.credential.username
        )
        FROM UserEntity u
        """,
            countQuery = """
        SELECT COUNT(u)
        FROM UserEntity u
        """
    )
    Page<UserFullDTO> findAllUsersFullDTO(Pageable pageable);

    Page<UserEntity> findByFirstNameContainingIgnoreCaseOrSurnameContainingIgnoreCase(
            String firstName,
            String surname,
            Pageable pageable
    );

}
