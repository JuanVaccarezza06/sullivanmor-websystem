package com.sullivan.agency.sullivan_api_service.services.properties;

import com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions.AddressValidationException;
import com.sullivan.agency.sullivan_api_service.exceptions.personalExceptions.NotCoincidenceException;
import com.sullivan.agency.sullivan_api_service.models.dtos.geography.ZoneDTO;
import com.sullivan.agency.sullivan_api_service.models.dtos.properties.*;
import com.sullivan.agency.sullivan_api_service.models.entity.actor.OwnerEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.AddressEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.CityEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.geography.ZoneEntity;
import com.sullivan.agency.sullivan_api_service.models.entity.properties.*;
import com.sullivan.agency.sullivan_api_service.repositories.properties.PropertyRepository;
import com.sullivan.agency.sullivan_api_service.repositories.properties.PropertySearchRepository;
import com.sullivan.agency.sullivan_api_service.services.actor.OwnerService;
import com.sullivan.agency.sullivan_api_service.services.geography.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class PropertyService {

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private PropertySearchRepository propertySearchRepository;

    @Autowired
    OwnerService ownerService;

    @Autowired
    CurrencyService currencyService;

    @Autowired
    AddressService addressService;

    @Autowired
    CityService cityService;
    @Autowired
    CountryService countryService;
    @Autowired
    ProvinceService provinceService;
    @Autowired
    ZoneService zoneService;
    @Autowired
    AmenityService amenityService;
    @Autowired
    OperationTypeService operationTypeService;
    @Autowired
    PropertyTypeService propertyTypeService;
    @Autowired
    ImageService imageService;
    @Autowired
    GeocodingService geocodingService; // <--- 1. Agregar esto

    @Transactional(readOnly = true)
    public PropertyEntity findById(Long id) {
        return propertyRepository
                .findById(id)
                .orElseThrow(
                        NotCoincidenceException::new
                );
    }

    @Transactional(readOnly = true)
    public List<PropertyEntity> findFeaturedProperties() {
        List<PropertyEntity> list = propertyRepository
                .findTop5ByOrderByPublicationDateDesc();
        if (list.isEmpty()) throw new NullPointerException("There is no featured properties to show.");
        return list;
    }

    @Transactional(rollbackFor = Exception.class)
    public PropertyEntity save(@Valid PropertyDTO dto) {

        // 1. Persistencia de entidades relacionadas
        OwnerEntity owner = ownerService.save(dto.getOwnerDTO());
        PropertyTypeEntity type = propertyTypeService.save(dto.getPropertyTypeDTO());
        OperationTypeEntity op = operationTypeService.save(dto.getOperationTypeDTO());
        CurrencyEntity currency = currencyService.findByIsoCode(dto.getCurrency().getIsoCode());

        // Variables clave para usar en el geocoding
        AddressEntity address = addressService.save(dto.getAddressDTO());
        ZoneEntity zone = zoneService.save(dto.getZoneDTO());

        System.out.println("Entidades relacionadas guardadas correctamente.");

        // 2. Construcción de la Propiedad
        PropertyEntity p = new PropertyEntity();
        p.setTitle(dto.getTitle());
        p.setDescription(dto.getDescription());
        p.setPrice(dto.getPrice());
        p.setPublicationDate(LocalDate.now());
        p.setYearConstruction(dto.getYearConstruction());
        p.setAreaStructure(dto.getAreaStructure());
        p.setTotalArea(dto.getTotalArea());
        p.setRooms(dto.getRooms());
        p.setBathrooms(dto.getBathrooms());
        p.setBedrooms(dto.getBedrooms());
        p.setCurrency(currency);
        p.setActive(true);

        // Asignación de relaciones
        p.setPropertyType(type);
        p.setOperationType(op);
        p.setAddressEntity(address);
        p.setZone(zone);
        p.setOwner(owner);
        p.setImages(new ArrayList<>());

        // 3. Cálculo de Coordenadas (Método extraído)
        // Le pasamos la propiedad, la dirección y la zona para que haga la magia.
        this.assignCoordinates(p, address, zone);

        // 4. Guardado Final
        PropertyEntity savedProperty = propertyRepository.save(p);

        // 5. Post-Procesamiento (Amenities e Imágenes)
        List<AmenityEntity> amenities = amenityService.prepareAmenities(dto.getAmenitiesList(), savedProperty);
        amenityService.saveAllEntities(amenities);
        savedProperty.setAmenitiesList(amenities);

        List<ImageEntity> finalImages = imageService.prepareImages(dto.getImageDTOList(), savedProperty);
        savedProperty.getImages().addAll(finalImages);

        return savedProperty;
    }

    /**
     * Construye la dirección completa, detecta el país, consulta el servicio de Geocoding
     * y asigna las coordenadas a la entidad PropertyEntity.
     */
    private void assignCoordinates(PropertyEntity p, AddressEntity address, ZoneEntity zone) {
        // --- CONSTRUCCIÓN INTELIGENTE DE LA DIRECCIÓN ---
        StringBuilder sb = new StringBuilder();

        // A. Calle Principal
        if (address.getMainStreet() != null) {
            sb.append(address.getMainStreet().trim());
        }

        // B. Altura
        if (address.getNumbering() != null) {
            sb.append(" ").append(address.getNumbering().intValue());
        }

        // C. Intersección
        if (address.getSecondaryStreet() != null && !address.getSecondaryStreet().trim().isEmpty()) {
            sb.append(" y ").append(address.getSecondaryStreet().trim());
        }

        // D. Contexto Geográfico
        if (zone != null && zone.getCity() != null) {
            CityEntity city = zone.getCity();

            // Ciudad
            sb.append(", ").append(city.getCityName().trim());

            // Provincia
            if (city.getProvince() != null) {
                sb.append(", ").append(city.getProvince().getProvinceName().trim());

                // País
                if (city.getProvince().getCountry() != null) {
                    sb.append(", ").append(city.getProvince().getCountry().getCountryName().trim());
                }
            }
        }

        String direccionFinal = sb.toString();

        // --- DETECCIÓN DEL PAÍS (Lógica AR / US / UY) ---
        String codigoPais = "ar"; // Default

        if (zone != null &&
                zone.getCity() != null &&
                zone.getCity().getProvince() != null &&
                zone.getCity().getProvince().getCountry() != null) {

            String nombrePais = zone.getCity().getProvince().getCountry().getCountryName().trim();

            if (nombrePais.equalsIgnoreCase("Estados Unidos") ||
                    nombrePais.equalsIgnoreCase("USA") ||
                    nombrePais.equalsIgnoreCase("United States")) {
                codigoPais = "us";
            } else if (nombrePais.equalsIgnoreCase("Uruguay")) {
                codigoPais = "uy";
            }
        }

        // --- GEOCODING Y VALIDACIÓN ---
        if (!direccionFinal.isEmpty()) {

            System.out.println("Direccion final: " + direccionFinal);
            System.out.println("Codigo Pais: " + codigoPais);

            // Llamada al servicio externo
            Optional<Double[]> coordsOptional = geocodingService.getCoordinates(direccionFinal, codigoPais);


            // VALIDACIÓN: Si no hay coordenadas, lanzamos excepción
            if (coordsOptional.isEmpty()) {
                throw new AddressValidationException(
                        "Google Maps could not find the address: '" + direccionFinal + "'. " +
                                "Please verify street, numbering, and zone."
                );
            }

            System.out.println("Cordinadas finales: " + coordsOptional);

            // Éxito: Asignamos coordenadas
            Double[] coords = coordsOptional.get();
            p.setLatitude(coords[0]);
            p.setLongitude(coords[1]);

        } else {
            throw new AddressValidationException("The address cannot be empty for geolocation.");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public PropertyEntity update(Long id, PropertyDTO propertyDTO) {

        PropertyEntity p = propertyRepository.findById(id)
                .orElseThrow(() -> new NotCoincidenceException("There is no property with id: " + id));

        // 1. Guardamos el estado ACTUAL de la dirección para comparar después
        AddressEntity oldAddress = p.getAddressEntity();
        ZoneEntity oldZone = p.getZone();

        // Campos simples
        p.setTitle(propertyDTO.getTitle());
        p.setDescription(propertyDTO.getDescription());
        p.setPrice(propertyDTO.getPrice());
        p.setPublicationDate(propertyDTO.getPublicationDate() != null ? propertyDTO.getPublicationDate() : LocalDate.now());
        p.setAreaStructure(propertyDTO.getAreaStructure());
        p.setTotalArea(propertyDTO.getTotalArea());
        p.setRooms(propertyDTO.getRooms());
        p.setBathrooms(propertyDTO.getBathrooms());
        p.setBedrooms(propertyDTO.getBedrooms());
        p.setYearConstruction(propertyDTO.getYearConstruction());
        p.setCurrency(currencyService.findByIsoCode(propertyDTO.getCurrency().getIsoCode()));
        p.setActive(true);

        // Relaciones simples
        p.setPropertyType(propertyTypeService.findThoseByName(propertyDTO.getPropertyTypeDTO().getTypeName()));
        p.setOperationType(operationTypeService.findThoseByName(propertyDTO.getOperationTypeDTO().getOperationName()));

        // 2. Actualizamos Address y Zone
        AddressEntity newAddress = addressService.save(propertyDTO.getAddressDTO());
        ZoneEntity newZone = zoneService.save(propertyDTO.getZoneDTO());

        p.setAddressEntity(newAddress);
        p.setZone(newZone);

        // --- LÓGICA DE ACTUALIZACIÓN DE COORDENADAS (CORREGIDA) ---

        // A. ¿Faltan coordenadas?
        boolean missingCoords = p.getLatitude() == null || p.getLongitude() == null;

        // B. ¿Cambió la dirección? (Comparamos campos clave para no gastar API de Google por gusto)
        // Nota: Si tus entidades tienen un equals() bien hecho, úsalo: !oldAddress.equals(newAddress)
        boolean addressChanged = !Objects.equals(oldAddress.getMainStreet(), newAddress.getMainStreet())
                || !Objects.equals(oldAddress.getNumbering(), newAddress.getNumbering())
                || !Objects.equals(oldAddress.getSecondaryStreet(), newAddress.getSecondaryStreet());

        // C. ¿Cambió la zona? (Ciudad, Provincia, etc)
        boolean zoneChanged = !oldZone.getId().equals(newZone.getId()); // O comparar nombres si el ID es el mismo pero cambió el contenido

        // Si falta info O cambió la dirección O cambió la zona -> Recalcular
        if (missingCoords || addressChanged || zoneChanged) {
            System.out.println("Dirección o Zona modificada: Recalculando coordenadas...");
            this.assignCoordinates(p, newAddress, newZone);
        }

        // --- FIN LÓGICA ---

        List<AmenityEntity> finalAmenities = amenityService.prepareAmenities(propertyDTO.getAmenitiesList(), p);
        List<AmenityEntity> amenityListManaged = p.getAmenitiesList();

        amenityListManaged.clear();
        amenityListManaged.addAll(finalAmenities);

        OwnerEntity finalOwner = ownerService.updateOwner(propertyDTO.getOwnerDTO());
        p.setOwner(finalOwner);

        imageService.syncImages(propertyDTO.getImageDTOList(), p.getImages(), p);
        return propertyRepository.saveAndFlush(p);
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<Map<String, String>> delete(Long id) {
        propertyRepository.deleteById(id);
        String msg = "The record with id " + id + " deleted successfully.";
        return ResponseEntity.ok(Collections.singletonMap("message", msg));
    }

    @Transactional(rollbackFor = Exception.class)
    public Page<PropertyEntity> findAll(Pageable pageable) {
        Page<PropertyEntity> page = propertyRepository.findAll(pageable);
        if (page.isEmpty()) throw new NullPointerException("The property page is empty");
        else return page;
    }

    @Transactional(rollbackFor = Exception.class)
    public Page<PropertyEntity> applyFilter(
            OperationTypeDTO operationTypeDTO,
            PropertyTypeDTO propertyTypeDTO,
            ZoneDTO zoneDTO,
            Double minPrice,
            Double maxPrice,
            Integer rooms,
            List<AmenityDTO> amenityDTOList,
            Integer page,
            Integer size
    ) {

        OperationTypeEntity operationTypeEntity = OperationTypeEntity.builder().operationName("").build();
        PropertyTypeEntity propertyTypeEntity = PropertyTypeEntity.builder().typeName("").build();
        ZoneEntity zoneEntity = ZoneEntity.builder().zoneName("").build();
        List<AmenityEntity> amenityEntities = new ArrayList<>();

        if (operationTypeDTO != null && !operationTypeDTO.getOperationName().isEmpty())
            operationTypeEntity = operationTypeService.findThoseByName(operationTypeDTO.getOperationName());
        if (propertyTypeDTO != null && !propertyTypeDTO.getTypeName().isEmpty())
            propertyTypeEntity = propertyTypeService.findThoseByName(propertyTypeDTO.getTypeName());
        if (zoneDTO != null && !zoneDTO.getZoneName().isEmpty())
            zoneEntity = zoneService.findThoseByName(zoneDTO.getZoneName());
        if (amenityDTOList != null && !amenityDTOList.isEmpty() && !amenityDTOList.getFirst().getAmenityName().isEmpty())
            amenityEntities = amenityService.findThoseByName(amenityDTOList);
        if (page == null || page < 0) throw new RuntimeException("The page is null");
        if (size == null || size < 0) throw new RuntimeException("The size is null");

        return propertySearchRepository.findAllByFiltersStrict(
                operationTypeEntity,
                propertyTypeEntity,
                zoneEntity,
                amenityEntities,
                minPrice,
                maxPrice,
                rooms,
                page,
                size
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public List<ZoneEntity> findAllZones() {
        return zoneService.findAll();
    }

    @Transactional(rollbackFor = Exception.class)
    public List<OperationTypeEntity> findAllOperationTypes() {
        return operationTypeService.findAll();
    }

    @Transactional(rollbackFor = Exception.class)
    public List<PropertyTypeEntity> findAllPropertyTypeEntity() {
        return propertyTypeService.findAll();
    }

    public List<PropertyDTO> getNearbyPropertiesSimple(Long id, double km) {
        // 1. Obtenemos la propiedad central
        PropertyEntity p = this.findById(id);

        // 2. Calculamos el "Delta" (cuánto nos movemos en grados para cubrir esos KM)
        // 1 grado latitud ~= 111 km.
        // Entonces: km / 111 = grados de desplazamiento.
        double range = km / 111.0;

        // 3. Definimos los límites del cuadrado
        double minLat = p.getLatitude() - range;
        double maxLat = p.getLatitude() + range;
        double minLng = p.getLongitude() - range;
        double maxLng = p.getLongitude() + range;

        // 4. Llamada limpia al repositorio
        List<PropertyEntity> properties = propertyRepository.findByLatitudeBetweenAndLongitudeBetween(
                minLat, maxLat, minLng, maxLng
        );

        // 5. Filtramos manualmente la propiedad actual para que no aparezca en la lista
        return properties.stream()
                .filter(prop -> !prop.getId().equals(id))
                .map(PropertyEntity::toDTO)
                .collect(Collectors.toList());
    }

}