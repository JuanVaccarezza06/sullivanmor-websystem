package com.sullivan.agency.sullivan_api_service.services.geography;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Optional;

@Service
public class GeocodingService {
    @Value("${google.maps.api-key}")
    private String apiKey;

    @Value("${google.maps.geocoding-url}")
    private String apiUrl;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    // Inyección de dependencias (RestTemplate viene de tu AppConfig)
    public GeocodingService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public Optional<Double[]> getCoordinates(String fullAddress, String countryCode) {
        // --- MODO SIMULACIÓN (Seguridad para no gastar sin querer) ---
        if ("PENDIENTE_DE_KEY".equals(apiKey) || apiKey == null || apiKey.isEmpty()) {
            System.out.println(">> [SIMULACIÓN] Usando coordenadas del Obelisco para: " + fullAddress);
            return Optional.of(new Double[]{-34.6037, -58.3816});
        }

        try {
            // Aseguramos que el código esté en minúsculas (Google prefiere "ar", "us")
            String regionCode = (countryCode != null) ? countryCode.toLowerCase() : "ar";

            URI uri = UriComponentsBuilder.fromHttpUrl(apiUrl)
                    .queryParam("address", fullAddress)
                    // 1. Región dinámica (ar, us, es, etc.)
                    .queryParam("region", regionCode)
                    // 2. Componente dinámico (country:AR, country:US)
                    .queryParam("components", "country:" + regionCode.toUpperCase())
                    .queryParam("key", apiKey)
                    .build()
                    .toUri();

            System.out.println(">> Google Request [" + regionCode + "]: " + uri);

            String response = restTemplate.getForObject(uri, String.class);

            JsonNode root = objectMapper.readTree(response);
            String status = root.path("status").asText();

            if ("OK".equals(status)) {
                JsonNode location = root.path("results").get(0)
                        .path("geometry").path("location");

                Double lat = location.path("lat").asDouble();
                Double lng = location.path("lng").asDouble();

                // Info extra: Vemos qué dirección formal encontró Google
                String foundAddress = root.path("results").get(0).path("formatted_address").asText();
                System.out.println("✅ Google encontró: " + foundAddress);

                return Optional.of(new Double[]{lat, lng});
            } else {
                System.err.println("❌ Error Geocoding API: " + status + " (Revisar dirección o cuotas)");
                return Optional.empty();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }
}