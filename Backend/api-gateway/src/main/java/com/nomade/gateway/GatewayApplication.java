package com.nomade.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API Gateway Nomade : point d'entrée unique (port 8085).
 * Les routes sont définies dans application.yml (configuration dynamique via Eureka, par défaut),
 * application-static.yml (Partie 2, méthode 2) ou config/StaticRoutesConfig (Partie 2, méthode 1).
 */
@SpringBootApplication
@EnableDiscoveryClient
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
