package tn.esprit.restaurant.dto.menu;

import jakarta.validation.constraints.*;
import tn.esprit.restaurant.entity.menu.MenuType;

public record MenuRequest(

        @NotNull(message = "restaurantId est obligatoire")
        @Positive(message = "restaurantId doit être positif")
        Long restaurantId,

        @NotBlank(message = "nom est obligatoire")
        @Size(max = 100, message = "nom : 100 caractères maximum")
        String nom,

        @NotNull(message = "type est obligatoire (PETIT_DEJEUNER, DEJEUNER ou DINER)")
        MenuType type,

        Boolean actif
) {
}