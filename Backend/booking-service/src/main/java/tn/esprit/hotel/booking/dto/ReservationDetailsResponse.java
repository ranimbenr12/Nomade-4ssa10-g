package tn.esprit.hotel.booking.dto;

import java.util.List;

public record ReservationDetailsResponse(ReservationResponse reservation,
                                         List<PaiementDto> paiements,
                                         UserDto client) {
}