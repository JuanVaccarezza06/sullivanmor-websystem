package com.sullivan.agency.sullivan_api_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Sin configuracion CORS: el frontend llama a la API por el mismo origen
 * (nginx hace de proxy de /api hacia este backend).
 */
@Configuration
public class AppConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
