package com.sullivan.agency.sullivan_api_service.config;

import com.sullivan.agency.sullivan_api_service.controllers.persons.UserControllerRest;
import com.sullivan.agency.sullivan_api_service.models.dtos.credentials.roles.RoleCredentialDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.credentials.roles.RoleDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.credentials.security.RegisterRequestDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.persons.users.UserFullDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.inquiries.MotiveEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.inquiries.StateEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.CurrencyEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.OperationTypeEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.PropertyTypeEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.security.RoleEntity;
import com.sullivan.agency.sullivan_api_service.repositories.inquiries.MotiveRepository;
import com.sullivan.agency.sullivan_api_service.repositories.inquiries.StateRepository;
import com.sullivan.agency.sullivan_api_service.repositories.properties.CurrencyRepository;
import com.sullivan.agency.sullivan_api_service.repositories.properties.OperationTypeRepository;
import com.sullivan.agency.sullivan_api_service.repositories.properties.PropertyTypeRepository;
import com.sullivan.agency.sullivan_api_service.repositories.security.RoleRepository;
import com.sullivan.agency.sullivan_api_service.services.actor.UserService;
import com.sullivan.agency.sullivan_api_service.services.security.AccountService;
import com.sullivan.agency.sullivan_api_service.services.security.RoleService;
import com.sullivan.agency.sullivan_api_service.models.entity.actor.UserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.management.relation.Role;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private CurrencyRepository currencyRepository;

    @Autowired
    private OperationTypeRepository operationTypeRepository;

    @Autowired
    private PropertyTypeRepository propertyTypeRepository;

    @Autowired
    private MotiveRepository motiveRepository;

    @Autowired
    private AccountService accountService;

    @Autowired
    private UserService userService;

    @Autowired
    private StateRepository stateRepository;

    @Autowired
    private RoleService roleService;

    @Value("${app.admin.username:admin}")
    private String adminUsername;

    @Value("${app.admin.email:admin@example.com}")
    private String adminEmail;

    @Value("${app.admin.phone:0000000000}")
    private String adminPhone;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(String... args) {
        // Verificamos si existen roles básicos
        createRoleIfNotExists("ADMIN");
        createRoleIfNotExists("USER");
        createRoleIfNotExists("DEFAULT");
        createRoleIfNotExists("AGENT");

        createMotiveIfNotExists("Venta de propiedades");
        createMotiveIfNotExists("Alquiler");
        createMotiveIfNotExists("Administración de propiedades");
        createMotiveIfNotExists("Tasación");
        createMotiveIfNotExists("Asesoría legal");
        createMotiveIfNotExists("Reformas y decoración");

        createStatesIfNotExists("CONTESTADO");
        createStatesIfNotExists("PENDIENTE");

        createAdminUserIfNotExists();

        // Verificamos si existen las monedas básicas
        createCurrencyIfNotExists("ARS", "$", "Peso Argentino");
        createCurrencyIfNotExists("USD", "US$", "Dólar Estadounidense");
        createCurrencyIfNotExists("EUR", "€", "Euro");

        createOperationTypeIfNotExists("Venta");
        createOperationTypeIfNotExists("Alquiler");
        createOperationTypeIfNotExists("Alquiler temporario");

        // Sin esto la tabla queda vacia en una base nueva, el select de tipo de
        // propiedad del alta aparece sin opciones y, como el campo es
        // obligatorio, no se puede crear ninguna propiedad. Ajusta la lista a
        // los tipos que maneje la inmobiliaria.
        createPropertyTypeIfNotExists("Casa");
        createPropertyTypeIfNotExists("Departamento");
        createPropertyTypeIfNotExists("PH");
        createPropertyTypeIfNotExists("Local comercial");
        createPropertyTypeIfNotExists("Oficina");
        createPropertyTypeIfNotExists("Lote");
    }

    private void createCurrencyIfNotExists(String isoCode, String symbol, String name) {
        // Usamos findById porque isoCode es la clave primaria (ID) de la tabla
        if (currencyRepository.findById(isoCode).isEmpty()) {
            CurrencyEntity currency = new CurrencyEntity(isoCode,symbol,name);

            currencyRepository.save(currency);
            System.out.println("✅ Currency created: " + isoCode);
        } else {
            System.out.println("✔️ Currency already exists: " + isoCode);
        }
    }

    private void createRoleIfNotExists(String roleName) {
        if (roleRepository.findByName(roleName).isEmpty()) {
            RoleEntity role = new RoleEntity();
            role.setName(roleName);
            roleRepository.save(role);
            System.out.println("✅ Role created: " + roleName);
        } else {
            System.out.println("✔️ Role already exists: " + roleName);
        }
    }

    private void createStatesIfNotExists(String state) {
        if (stateRepository.findByStateName(state).isEmpty()) {
            StateEntity stateEntity = new StateEntity();
            stateEntity.setStateName(state);
            stateRepository.save(stateEntity);
            System.out.println("✅ State created: " + state);
        } else {
            System.out.println("✔️ State already exists: " + state);
        }
    }

    /**
     * Crea la cuenta de administrador inicial a partir de variables de entorno
     * (ADMIN_USERNAME, ADMIN_EMAIL, ADMIN_PHONE, ADMIN_PASSWORD). Nunca hay
     * credenciales en el codigo: si falta ADMIN_PASSWORD no se crea nada.
     */
    private void createAdminUserIfNotExists() {
        if (adminPassword == null || adminPassword.isBlank()) {
            System.out.println("⚠️ ADMIN_PASSWORD no definida: no se crea el admin inicial.");
            return;
        }

        if (userService.findByEmail(adminEmail).isPresent()
                || userService.findByUsernameInOptional(adminUsername).isPresent()) {
            System.out.println("✔️ Admin user already exists: " + adminUsername);
            return;
        }

        RegisterRequestDTO registerRequestDTO = RegisterRequestDTO.builder()
                .firstName("Administrador")
                .surname("Sistema")
                .email(adminEmail)
                .numberPhone(adminPhone)
                .username(adminUsername)
                .password(adminPassword)
                .build();

        UserEntity admin = accountService.register(registerRequestDTO);
        admin.getCredential().addRole(roleService.findByName("ADMIN"));
        System.out.println("✅ Admin user created: " + adminUsername);
    }

    private void createMotiveIfNotExists(String motiveName) {
        if (motiveRepository.findByMotiveName(motiveName).isEmpty()) {
            MotiveEntity motiveEntity = new MotiveEntity();
            motiveEntity.setMotiveName(motiveName);
            motiveRepository.save(motiveEntity);
            System.out.println("✅ Motive created: " + motiveName);
        } else {
            System.out.println("✔️ Motive already exists: " + motiveName);
        }
    }

    private void createPropertyTypeIfNotExists(String typeName) {
        if (propertyTypeRepository.findByTypeName(typeName).isEmpty()) {
            PropertyTypeEntity propertyType = new PropertyTypeEntity();
            propertyType.setTypeName(typeName);

            propertyTypeRepository.save(propertyType);
            System.out.println("✅ Property Type created: " + typeName);
        } else {
            System.out.println("✔️ Property Type already exists: " + typeName);
        }
    }

    private void createOperationTypeIfNotExists(String operationName) {
        if (operationTypeRepository.findByOperationName(operationName).isEmpty()) {
            OperationTypeEntity operationType = new OperationTypeEntity();
            operationType.setOperationName(operationName); // O usa el constructor si no usas setters

            operationTypeRepository.save(operationType);
            System.out.println("✅ Operation Type created: " + operationName);
        } else {
            System.out.println("✔️ Operation Type already exists: " + operationName);
        }
    }


}
