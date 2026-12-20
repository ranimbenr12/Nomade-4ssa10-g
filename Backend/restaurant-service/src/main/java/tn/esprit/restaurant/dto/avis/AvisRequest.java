package tn.esprit.restaurant.dto.avis;

import java.util.UUID;
import jakarta.validation.constraints.*;

public record AvisRequest(

        @NotNull(message = "restaurantId est obligatoire")
        @Positive(message = "restaurantId doit être positif")
        Long restaurantId,

        @NotNull(message = "clientId est obligatoire")
        UUID clientId,

        @NotNull(message = "note est obligatoire")
        @Min(value = 1, message = "note doit être entre 1 et 5")
        @Max(value = 5, message = "note doit être entre 1 et 5")
        Integer note,

        @Size(max = 1000, message = "commentaire : 1000 caractères maximum")
        String commentaire
) {
}