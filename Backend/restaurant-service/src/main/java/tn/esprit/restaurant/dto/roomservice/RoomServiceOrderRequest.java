package tn.esprit.restaurant.dto.roomservice;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record RoomServiceOrderRequest(

        @NotNull(message = "restaurantId est obligatoire")
        @Positive(message = "restaurantId doit être positif")
        Long restaurantId,

        @NotNull(message = "clientId est obligatoire")
        @Positive(message = "clientId doit être positif")
        Long clientId,

        @NotNull(message = "sejourId est obligatoire")
        @Positive(message = "sejourId doit être positif")
        Long sejourId,

        @NotBlank(message = "numeroChambre est obligatoire")
        @Size(max = 10, message = "numeroChambre : 10 caractères maximum")
        String numeroChambre,

        @NotEmpty(message = "la commande doit contenir au moins un plat")
        @Valid
        List<OrderLineRequest> lignes
) {
}