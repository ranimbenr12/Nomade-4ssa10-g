package tn.esprit.restaurant.dto.table;

import jakarta.validation.constraints.*;
import tn.esprit.restaurant.entity.table.TableStatus;

public record RestaurantTableRequest(

        @NotNull(message = "restaurantId est obligatoire")
        @Positive(message = "restaurantId doit être positif")
        Long restaurantId,

        @NotNull(message = "numero est obligatoire")
        @Positive(message = "numero doit être positif")
        Integer numero,

        @NotNull(message = "capacite est obligatoire")
        @Min(value = 1, message = "capacite doit être >= 1")
        @Max(value = 50, message = "capacite doit être <= 50")
        Integer capacite,

        TableStatus statut
) {
}