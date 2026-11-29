package tn.esprit.restaurant.dto.reservation;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;
import tn.esprit.restaurant.entity.reservation.TableReservationStatus;
import tn.esprit.restaurant.entity.reservation.TypeClient;

public record TableReservationRequest(

        @NotNull(message = "restaurantId est obligatoire")
        @Positive(message = "restaurantId doit être positif")
        Long restaurantId,

        @Positive(message = "tableId doit être positif")
        Long tableId,

        @NotNull(message = "clientId est obligatoire")
        @Positive(message = "clientId doit être positif")
        Long clientId,

        @Positive(message = "sejourId doit être positif")
        Long sejourId,

        @NotNull(message = "typeClient est obligatoire (RESIDENT ou PASSAGER)")
        TypeClient typeClient,

        @NotNull(message = "date est obligatoire (format AAAA-MM-JJ)")
        LocalDate date,

        @NotNull(message = "heure est obligatoire (format HH:mm)")
        LocalTime heure,

        @NotNull(message = "nbPersonnes est obligatoire")
        @Min(value = 1, message = "nbPersonnes doit être >= 1")
        @Max(value = 50, message = "nbPersonnes doit être <= 50")
        Integer nbPersonnes,

        @Size(max = 300, message = "demandeSpeciale : 300 caractères maximum")
        String demandeSpeciale,

        TableReservationStatus statut
) {
}