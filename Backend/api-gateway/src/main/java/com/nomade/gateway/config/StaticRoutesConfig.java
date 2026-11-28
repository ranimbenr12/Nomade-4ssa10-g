package com.nomade.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Partie 2 - méthode 1 : relation Gateway -> microservice déclarée dans une classe de configuration.
 * Route = id + predicate (path) + uri. Actif uniquement avec le profil "java-routes".
 *
 * Variante dynamique (Partie 3, méthode 1) : remplacer l'uri par "lb://transport-service".
 */
@Configuration
@Profile("java-routes")
public class StaticRoutesConfig {

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("TRANSPORT", r -> r
                        .path("/vehicules/**", "/locations/**", "/navettes/**", "/reservations-navette/**")
                        .uri("http://localhost:8084"))
                .route("TRANSPORT-DOCS", r -> r
                        .path("/transport/v3/api-docs")
                        .filters(f -> f.rewritePath("/transport/(?<segment>.*)", "/${segment}"))
                        .uri("http://localhost:8084"))
                .build();
    }
}
