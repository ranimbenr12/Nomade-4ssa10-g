package tn.esprit.restaurant.dto.restaurant;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import tn.esprit.restaurant.entity.restaurant.RestaurantStatus;

public record RestaurantRequest(

        @NotNull(message = "hotelId est obligatoire")
        @Positive(message = "hotelId doit être positif")
        Long hotelId,

        @NotBlank(message = "hotelNom est obligatoire")
        @Size(max = 100, message = "hotelNom : 100 caractères maximum")
        String hotelNom,

        @NotNull(message = "prestataireId est obligatoire")
        @Positive(message = "prestataireId doit être positif")
        Long prestataireId,

        @NotBlank(message = "nom est obligatoire")
        @Size(max = 100, message = "nom : 100 caractères maximum")
        String nom,

        @NotBlank(message = "typeCuisine est obligatoire")
        @Size(max = 60, message = "typeCuisine : 60 caractères maximum")
        String typeCuisine,

        @NotBlank(message = "emplacement est obligatoire")
        @Size(max = 150, message = "emplacement : 150 caractères maximum")
        String emplacement,

        @NotNull(message = "prixMoyenParPersonne est obligatoire")
        @PositiveOrZero(message = "prixMoyenParPersonne doit être >= 0")
        BigDecimal prixMoyenParPersonne,

        @Min(value = 0, message = "reductionResidentPourcent doit être >= 0")
        @Max(value = 100, message = "reductionResidentPourcent doit être <= 100")
        Integer reductionResidentPourcent,

        @Size(max = 100, message = "horaires : 100 caractères maximum")
        String horaires,

        Boolean livraisonChambreActive,
        RestaurantStatus statut
) {
}