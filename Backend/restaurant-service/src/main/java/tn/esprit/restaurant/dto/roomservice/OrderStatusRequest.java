package tn.esprit.restaurant.dto.roomservice;

import jakarta.validation.constraints.*;
import tn.esprit.restaurant.entity.roomservice.OrderStatus;

public record OrderStatusRequest(

        @NotNull(message = "statut est obligatoire (EN_PREPARATION, LIVREE ou ANNULEE)")
        OrderStatus statut
) {
}