package tn.esprit.restaurant.dto.soireereservation;

import java.util.UUID;
import jakarta.validation.constraints.*;
import tn.esprit.restaurant.entity.reservation.TypeClient;

public record SoireeReservationRequest(

        @NotNull(message = "soireeId est obligatoire")
        @Positive(message = "soireeId doit être positif")
        Long soireeId,

        @NotNull(message = "clientId est obligatoire")
        UUID clientId,

        UUID sejourId,

        @NotNull(message = "typeClient est obligatoire (RESIDENT ou PASSAGER)")
        TypeClient typeClient,

        @NotNull(message = "nbPlaces est obligatoire")
        @Min(value = 1, message = "nbPlaces doit être >= 1")
        @Max(value = 20, message = "nbPlaces doit être <= 20")
        Integer nbPlaces
) {
}