package tn.esprit.hotel.booking.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.hotel.booking.dto.SejourActifResponse;
import tn.esprit.hotel.booking.dto.StayInfoResponse;
import tn.esprit.hotel.booking.service.ReservationService;

import java.util.UUID;

// Endpoints appelés par les autres microservices (Activity, Restaurant, Transport) avec OpenFeign
@RestController
public class InternalReservationController {

    private final ReservationService reservationService;

    public InternalReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping({"/api/reservations/active", "/api/bookings/active"})
    public SejourActifResponse sejourActif(@RequestParam UUID clientId, @RequestParam UUID hotelId) {
        return reservationService.sejourActif(clientId, hotelId);
    }

    @GetMapping("/api/reservations/{id}/stay-info")
    public StayInfoResponse stayInfo(@PathVariable UUID id) {
        return reservationService.stayInfo(id);
    }
}