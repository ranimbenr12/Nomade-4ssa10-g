package tn.esprit.restaurant.dto.avis;

import java.time.LocalDateTime;

public record AvisResponse(
        Long id,
        Long restaurantId,
        Long clientId,
        int note,
        String commentaire,
        LocalDateTime date
) {
}