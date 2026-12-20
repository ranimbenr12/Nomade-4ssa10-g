package tn.esprit.restaurant.dto.soireereservation;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import tn.esprit.restaurant.entity.reservation.TypeClient;
import tn.esprit.restaurant.entity.soireereservation.SoireeReservationStatus;

public record SoireeReservationResponse(
        Long id,
        Long soireeId,
        String soireeTitre,
        Long clientId,
        Long sejourId,
        TypeClient typeClient,
        int nbPlaces,
        BigDecimal montant,
        LocalDateTime dateReservation,
        SoireeReservationStatus statut
) {
}