package tn.esprit.hotel.booking.feignClient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import tn.esprit.hotel.booking.dto.PaiementDto;

import java.util.List;
import java.util.UUID;

// name = nom du service dans Eureka (spring.application.name de Payment) — aucune URL ni port en dur
@FeignClient(name = "payment-service")
public interface PaymentClient {

    // chemin exact du contrôleur de Payment
    @GetMapping("/api/paiements")
    List<PaiementDto> findByReservation(@RequestParam("reservationId") UUID reservationId);
}