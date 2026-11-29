package tn.esprit.restaurant.dto.menu;

import tn.esprit.restaurant.entity.menu.MenuType;

public record MenuResponse(
        Long id,
        Long restaurantId,
        String nom,
        MenuType type,
        boolean actif
) {
}