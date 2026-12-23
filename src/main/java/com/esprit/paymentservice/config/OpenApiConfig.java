package com.esprit.paymentservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        // La première URL est celle utilisée par défaut dans Swagger.
        // Garder le Gateway en premier évite l'erreur "Failed to fetch".
        return new OpenAPI().servers(List.of(
                new Server().url("http://localhost:5000/payment"),
                new Server().url("http://localhost:8097")
        ));
    }
}