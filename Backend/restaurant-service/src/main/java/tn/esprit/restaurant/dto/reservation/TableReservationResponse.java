package tn.esprit.restaurant.dto.reservation;

import java.util.UUID;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import tn.esprit.restaurant.entity.reservation.TableReservationStatus;
import tn.esprit.restaurant.entity.reservation.TypeClient;

public record TableReservationResponse(
        Long id,
        Long restaurantId,
        Long tableId,
        UUID clientId,
        UUID sejourId,
        TypeClient typeClient,
        LocalDate date,
        LocalTime heure,
        int nbPersonnes,
        BigDecimal montantEstime,
        String demandeSpeciale,
        TableReservationStatus statut
) {
}