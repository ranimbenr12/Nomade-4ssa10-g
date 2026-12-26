package com.nomade.transport.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

/**
 * Communication SYNCHRONE avec Booking (OpenFeign).
 * name = nom du service dans Eureka : aucune URL ni port en dur, l'adresse est trouvée
 * dans Eureka et le load balancer choisit l'instance.
 */
@FeignClient(name = "booking-service")
public interface BookingClient {

    /** Endpoint interne de Booking prévu pour Transport : hôtel + dates du séjour. */
    @GetMapping("/api/reservations/{id}/stay-info")
    StayInfo stayInfo(@PathVariable("id") UUID reservationId);
}
