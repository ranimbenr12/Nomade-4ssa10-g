package tn.esprit.restaurant.dto.plat;

import java.math.BigDecimal;
import tn.esprit.restaurant.entity.plat.PlatCategorie;

public record PlatResponse(
        Long id,
        Long menuId,
        String nom,
        String description,
        BigDecimal prix,
        PlatCategorie categorie,
        String allergenes,
        boolean disponible
) {
}