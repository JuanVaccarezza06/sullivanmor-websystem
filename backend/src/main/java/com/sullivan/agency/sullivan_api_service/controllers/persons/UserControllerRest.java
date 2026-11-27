package com.sullivan.agency.sullivan_api_service.controllers.persons;

import com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions.NotCoincidenceException;
import com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions.UserDoesNotHaveRoles;
import com.sullivan.agency.sullivan_api_service.models.dtos.credentials.roles.RoleDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.credentials.security.ChangePasswordRequestDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.persons.users.ProfileUpdateDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.persons.users.UserDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.persons.users.UserFullDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.actor.UserEntity;
import com.sullivan.agency.sullivan_api_service.services.actor.UserService;
import com.sullivan.agency.sullivan_api_service.services.security.CredentialService;
import com.sullivan.agency.sullivan_api_service.services.security.CurrentAccountService;
import com.sullivan.agency.sullivan_api_service.services.security.SessionRevocationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Dos grupos de endpoints, separados por ruta (y protegidos en SecurityConfig):
 *
 *  - /users/me/**  -> la cuenta propia. La cuenta sale de la sesion
 *                     (CurrentAccountService); no reciben id, email ni username.
 *  - /users/**     -> gestion de cuentas ajenas. Solo ADMIN.
 */
@RestController
@RequestMapping("/users")
@Tag(name = "Users", description = "Own account (/users/me) and account management (admin)")
public class UserControllerRest {

    private final UserService userService;
    private final CredentialService credentialService;
    private final CurrentAccountService currentAccount;
    private final SessionRevocationService sessionRevocation;

    public UserControllerRest(UserService userService,
                              CredentialService credentialService,
                              CurrentAccountService currentAccount,
                              SessionRevocationService sessionRevocation) {
        this.userService = userService;
        this.credentialService = credentialService;
        this.currentAccount = currentAccount;
        this.sessionRevocation = sessionRevocation;
    }

    // =========================== Cuenta propia ===========================

    @GetMapping("/me")
    public ResponseEntity<UserFullDTO> me() {
        return ResponseEntity.ok(currentAccount.require().toFullDto());
    }

    /** Actualiza los datos personales propios. El username no se cambia desde aca. */
    @PutMapping("/me")
    public ResponseEntity<UserFullDTO> updateMe(@Valid @RequestBody ProfileUpdateDTO body) {
        UserEntity me = currentAccount.require();
        return ResponseEntity.ok(userService.updateProfile(me, body, null).toFullDto());
    }

    /** Cambia la contrasena propia y cierra todas las demas sesiones de la cuenta. */
    @PutMapping("/me/password")
    public ResponseEntity<Map<String, String>> changeMyPassword(@Valid @RequestBody ChangePasswordRequestDTO body,
                                                                HttpSession session) {
        String username = currentAccount.require().getCredential().getUsername();
        credentialService.changePassword(username, body);
        sessionRevocation.revokeAllExcept(username, session.getId());
        return ResponseEntity.ok(Map.of("message", "Password updated successfully."));
    }

    // ==================== Gestion de cuentas (solo admin) ====================

    @GetMapping("/find-by-id/{id}")
    public ResponseEntity<UserFullDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.findById(id).toFullDto());
    }

    @GetMapping("/find-roles-by-username")
    public ResponseEntity<List<RoleDTO>> findRolesByUsername(@RequestParam String username) {
        List<RoleDTO> list = userService.findRolesDTOByUsername(username);
        if (list.isEmpty()) throw new UserDoesNotHaveRoles();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/find-by-email")
    public ResponseEntity<UserFullDTO> findByEmail(@RequestParam("email") String email) {
        UserEntity u = userService.findByEmail(email)
                .orElseThrow(() -> new NotCoincidenceException("User not found"));
        return ResponseEntity.ok(u.toFullDto());
    }

    @GetMapping("/find-by-phone")
    public ResponseEntity<UserFullDTO> findByPhone(@RequestParam("phone") String numberPhone) {
        return ResponseEntity.ok(userService.findByPhone(numberPhone).toFullDto());
    }

    @GetMapping("/find-all-full-users")
    public ResponseEntity<PagedModel<EntityModel<UserFullDTO>>> findAllFull(
            @PageableDefault(page = 0, size = 8) Pageable pageable,
            PagedResourcesAssembler<UserFullDTO> assembler) {
        return ResponseEntity.ok(assembler.toModel(userService.findAllFullUsers(pageable)));
    }

    @GetMapping("/find-all")
    public ResponseEntity<List<UserDTO>> findAll() {
        return ResponseEntity.ok(userService.findAll().stream().map(UserEntity::toDTO).toList());
    }

    @GetMapping("/find-by-name")
    public ResponseEntity<PagedModel<EntityModel<UserDTO>>> findByName(
            @RequestParam String name,
            Pageable pageable,
            PagedResourcesAssembler<UserDTO> assembler) {
        Page<UserDTO> page = userService.findByName(name, pageable).map(UserEntity::toDTO);
        return ResponseEntity.ok(assembler.toModel(page));
    }

    /** El admin edita una cuenta ajena (incluido el username). */
    @PutMapping("/update")
    public ResponseEntity<UserFullDTO> update(@RequestParam String email, @Valid @RequestBody UserFullDTO body) {
        UserEntity target = userService.findByEmail(email)
                .orElseThrow(() -> new NotCoincidenceException("User not found"));
        ProfileUpdateDTO profile = new ProfileUpdateDTO(
                body.getFirstName(), body.getSurname(), body.getEmail(), body.getNumberPhone());
        return ResponseEntity.ok(userService.updateProfile(target, profile, body.getUsername()).toFullDto());
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Map<String, String>> deleteById(@PathVariable Long id) {
        userService.delete(userService.findById(id));
        return ResponseEntity.ok(Map.of("message", "User deleted."));
    }

    @DeleteMapping("/deleteByEmail/{email}")
    public ResponseEntity<Map<String, String>> deleteByEmail(@PathVariable String email) {
        UserEntity target = userService.findByEmail(email)
                .orElseThrow(() -> new NotCoincidenceException("User not found"));
        userService.delete(target);
        return ResponseEntity.ok(Map.of("message", "User deleted."));
    }
}
