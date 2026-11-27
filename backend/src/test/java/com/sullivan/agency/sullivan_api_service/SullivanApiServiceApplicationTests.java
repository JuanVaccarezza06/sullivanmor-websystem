package com.sullivan.agency.sullivan_api_service;

import com.sullivan.agency.sullivan_api_service.models.dtos.properties.AmenityDTO;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.CityEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.CountryEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.ProvinceEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.ZoneEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.AmenityEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.security.RoleEntity;
import com.sullivan.agency.sullivan_api_service.repositories.geography.ZoneRepository;
import com.sullivan.agency.sullivan_api_service.repositories.properties.AmenityRepository;
import com.sullivan.agency.sullivan_api_service.services.properties.AmenityService;
import com.sullivan.agency.sullivan_api_service.services.security.RoleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.List;


@SpringBootTest
class SullivanApiServiceApplicationTests {

    @Autowired
    private ZoneRepository zoneRepository;

    @Autowired
    private AmenityRepository amenityRepository;

    @Autowired
    private AmenityService amenityService;

    @Autowired
    private RoleService roleService;

    @Test
    void test() {
    }

    @Test
    void checkInstanceOfArrayFromDB() {
        List<AmenityEntity> lista = amenityService.findThoseByName(List.of(
                new AmenityDTO("SUM",false),
                new AmenityDTO("Parrilla",false)
        ));


        // PRUEBA: Imprimir en consola el tipo de objeto real
        System.out.println("--- INSPECCIÓN DE HIBERNATE ---");
        System.out.println("Clase de la lista: " + lista.getClass().getName());
        System.out.println("¿Es ArrayList?: " + (lista instanceof java.util.ArrayList));
        System.out.println("-------------------------------");

    }

    @Test
    void checkIfAmenityFeaturedIsWorking() {
        List<AmenityEntity> lista = amenityService.findAll();
        List<AmenityEntity> newlista = lista.stream().filter(AmenityEntity::getIsFeatured).toList();

        // PRUEBA: Imprimir en consola el tipo de objeto real
        System.out.println("--- INSPECCIÓN ---");
        System.out.println("Estas son Featured: \n\n" );
        newlista.forEach(value -> System.out.println(value.getAmenityName()));
        System.out.println("-------------------------------");

    }

}



