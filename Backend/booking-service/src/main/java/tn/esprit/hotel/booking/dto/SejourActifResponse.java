//ce que Booking fournit à Activity et Restaurant

package tn.esprit.hotel.booking.dto;

import tn.esprit.hotel.booking.entity.Reservation;
import tn.esprit.hotel.booking.enums.StatutReservation;

import java.time.LocalDate;
import java.util.UUID;

public record SejourActifResponse(UUID reservationId, UUID clientId, UUID hotelId, UUID chambreId,
                                  LocalDate dateDebut, LocalDate dateFin, StatutReservation statut) {

    public static SejourActifResponse from(Reservation r) {
        return new SejourActifResponse(r.getId(), r.getClientId(), r.getHotelId(),
                r.getChambre().getId(), r.getDateDebut(), r.getDateFin(), r.getStatut());
    }
}