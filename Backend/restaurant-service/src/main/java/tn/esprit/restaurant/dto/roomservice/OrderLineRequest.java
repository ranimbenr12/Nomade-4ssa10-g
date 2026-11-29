package tn.esprit.restaurant.dto.roomservice;

import jakarta.validation.constraints.*;

public record OrderLineRequest(

        @NotNull(message = "platId est obligatoire")
        @Positive(message = "platId doit être positif")
        Long platId,

        @NotNull(message = "quantite est obligatoire")
        @Min(value = 1, message = "quantite doit être >= 1")
        @Max(value = 20, message = "quantite doit être <= 20")
        Integer quantite
) {
}