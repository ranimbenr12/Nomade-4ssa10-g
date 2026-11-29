package tn.esprit.restaurant.dto.table;

import tn.esprit.restaurant.entity.table.TableStatus;

public record RestaurantTableResponse(
        Long id,
        Long restaurantId,
        int numero,
        int capacite,
        TableStatus statut
) {
}