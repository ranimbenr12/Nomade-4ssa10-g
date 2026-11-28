package com.nomade.gateway.config;

import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.context.annotation.Configuration;

/**
 * Partie 3 - question 3 : stratégie Random appliquée UNIQUEMENT au service transport-service.
 * Les autres services gardent la stratégie par défaut (Round Robin).
 * Pour revenir au Round Robin sur Transport, commentez l'annotation ci-dessous.
 */
@Configuration
@LoadBalancerClient(name = "transport-service", configuration = TransportLoadBalancerConfig.class)
public class LoadBalancerConfig {
}
