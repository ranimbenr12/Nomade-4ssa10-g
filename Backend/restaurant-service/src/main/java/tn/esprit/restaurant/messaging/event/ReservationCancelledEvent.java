package tn.esprit.restaurant.messaging.event;

import java.time.Instant;
import java.util.UUID;

/** Publié par Booking sur booking.reservation-cancelled. reservationId (Booking) = sejourId (Restaurant) */
public record ReservationCancelledEvent(
        UUID eventId,
        UUID reservationId,
        UUID clientId,
        UUID hotelId,
        Instant occurredAt
) {
}