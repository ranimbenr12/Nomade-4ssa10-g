package tn.esprit.restaurant.dto.restaurant;

import java.time.LocalDate;
import java.util.UUID;

public record ResidentResponse(
        Long restaurantId,
        String restaurantNom,
        UUID hotelId,
        String hotelNom,
        UUID clientId,
        boolean resident,
        UUID sejourId,
        LocalDate dateDebut,
        LocalDate dateFin,
        int reductionResidentPourcent,
        String informationFormule
) {
}