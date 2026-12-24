//ce que Booking fournit à Transport

package tn.esprit.hotel.booking.dto;

import java.time.LocalDate;
import java.util.UUID;

public record StayInfoResponse(UUID reservationId, UUID clientId, UUID hotelId,
                               String hotelNom, String hotelAdresse, String hotelVille,
                               LocalDate dateDebut, LocalDate dateFin, int nbPersonnes) {
}