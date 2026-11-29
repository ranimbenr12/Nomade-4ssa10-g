package tn.esprit.restaurant.dto.soiree;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SoireeThemeResponse(
        Long id,
        Long restaurantId,
        String titre,
        String theme,
        LocalDateTime dateHeure,
        BigDecimal prixParPersonne,
        int placesTotal,
        int placesRestantes
) {
}