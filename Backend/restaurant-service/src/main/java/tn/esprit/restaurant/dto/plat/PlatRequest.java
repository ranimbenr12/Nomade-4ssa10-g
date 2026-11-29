package tn.esprit.restaurant.dto.plat;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import tn.esprit.restaurant.entity.plat.PlatCategorie;

public record PlatRequest(

        @NotNull(message = "menuId est obligatoire")
        @Positive(message = "menuId doit être positif")
        Long menuId,

        @NotBlank(message = "nom est obligatoire")
        @Size(max = 100, message = "nom : 100 caractères maximum")
        String nom,

        @Size(max = 500, message = "description : 500 caractères maximum")
        String description,

        @NotNull(message = "prix est obligatoire")
        @Positive(message = "prix doit être > 0")
        BigDecimal prix,

        @NotNull(message = "categorie est obligatoire (ENTREE, PLAT, DESSERT ou BOISSON)")
        PlatCategorie categorie,

        @Size(max = 200, message = "allergenes : 200 caractères maximum")
        String allergenes,

        Boolean disponible
) {
}