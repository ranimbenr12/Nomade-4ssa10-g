package tn.esprit.restaurant.messaging.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/** Publié sur restaurant.table-reserved → Notification (email de confirmation) */
public record TableReservedEvent(
        UUID eventId,
        Long reservationId,
        Long restaurantId,
        String restaurantNom,
        UUID hotelId,
        UUID clientId,
        UUID sejourId,
        String typeClient,
        LocalDate date,
        LocalTime heure,
        int nbPersonnes,
        BigDecimal montantEstime,
        Instant occurredAt
) {
}