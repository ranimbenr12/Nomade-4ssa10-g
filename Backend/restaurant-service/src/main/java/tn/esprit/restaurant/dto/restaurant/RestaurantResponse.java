package tn.esprit.restaurant.dto.restaurant;

import java.util.UUID;
import java.math.BigDecimal;
import tn.esprit.restaurant.entity.restaurant.RestaurantStatus;

public record RestaurantResponse(
        Long id,
        UUID hotelId,
        String hotelNom,
        UUID prestataireId,
        String nom,
        String typeCuisine,
        String emplacement,
        BigDecimal prixMoyenParPersonne,
        int reductionResidentPourcent,
        String horaires,
        boolean livraisonChambreActive,
        RestaurantStatus statut
) {
}