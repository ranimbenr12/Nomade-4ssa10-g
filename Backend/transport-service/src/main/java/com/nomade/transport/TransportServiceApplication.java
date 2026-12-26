package com.nomade.transport;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@OpenAPIDefinition(
        info = @Info(title = "Transport Service API", version = "1.0",
                description = "Location de voitures et navettes aéroport-hôtel — Projet Nomade"),
        // "/" = l'URL d'appel est relative à la page qui affiche Swagger :
        // les requêtes "Try it out" passent donc par la Gateway quand on est sur le portail unifié.
        servers = @Server(url = "/", description = "Serveur courant (direct ou via la Gateway)"))
public class TransportServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TransportServiceApplication.class, args);
    }
}
