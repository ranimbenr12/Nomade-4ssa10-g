package tn.esprit.restaurant.client.booking;

import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "booking-service", fallbackFactory = BookingClientFallbackFactory.class)
public interface BookingClient {

    /** Séjour en cours du client dans cet hôtel : 200 si oui, 404 sinon */
    @GetMapping("/api/bookings/active")
    SejourActifResponse getSejourActif(@RequestParam("clientId") UUID clientId,
                                       @RequestParam("hotelId") UUID hotelId);
}