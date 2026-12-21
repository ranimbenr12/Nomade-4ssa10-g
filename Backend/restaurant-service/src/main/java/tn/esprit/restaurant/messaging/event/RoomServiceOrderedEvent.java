package tn.esprit.restaurant.messaging.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Publié sur restaurant.room-service-ordered → Notification (alerte) */
public record RoomServiceOrderedEvent(
        UUID eventId,
        Long commandeId,
        Long restaurantId,
        String restaurantNom,
        UUID hotelId,
        UUID clientId,
        UUID sejourId,
        String numeroChambre,
        int nbArticles,
        BigDecimal total,
        Instant occurredAt
) {
}