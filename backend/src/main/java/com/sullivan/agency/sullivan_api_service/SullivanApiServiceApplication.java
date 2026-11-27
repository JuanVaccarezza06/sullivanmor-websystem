package com.sullivan.agency.sullivan_api_service;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(
		info = @Info(
				title       = "API-service-sullivan-realty",
				version     = "BETA v0",
				description = "API RESTFUL; orientada a la administracion de propiedades.",
				contact     = @Contact(
						name  = "Inmobiliaria sullivan",
						email = "example@gmail.com",
						url   = "https://url-example.com"
				)
		),
		servers = {
				@Server(url = "http://localhost:8080", description = "Servidor local"),
				@Server(url = "example@gmail.com", description = "Producción")
		},
		security = {
		}
)
@SpringBootApplication()
public class SullivanApiServiceApplication {
	public static void main(String[] args) {
		SpringApplication.run(SullivanApiServiceApplication.class, args);
	}
}
