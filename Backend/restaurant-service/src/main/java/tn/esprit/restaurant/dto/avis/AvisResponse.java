package tn.esprit.restaurant.dto.avis;

import java.util.UUID;
import java.time.LocalDateTime;

public record AvisResponse(
        Long id,
        Long restaurantId,
        UUID clientId,
        int note,
        String commentaire,
        LocalDateTime date
) {
}