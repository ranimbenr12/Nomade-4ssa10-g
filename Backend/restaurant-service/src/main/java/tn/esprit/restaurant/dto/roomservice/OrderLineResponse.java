package tn.esprit.restaurant.dto.roomservice;

import java.math.BigDecimal;

public record OrderLineResponse(
        Long id,
        Long platId,
        String platNom,
        int quantite,
        BigDecimal prixUnitaire
) {
}