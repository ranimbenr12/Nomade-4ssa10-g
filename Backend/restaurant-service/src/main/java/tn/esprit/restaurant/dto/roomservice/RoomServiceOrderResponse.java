package tn.esprit.restaurant.dto.roomservice;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import tn.esprit.restaurant.entity.roomservice.OrderStatus;

public record RoomServiceOrderResponse(
        Long id,
        Long restaurantId,
        Long clientId,
        Long sejourId,
        String numeroChambre,
        BigDecimal total,
        LocalDateTime dateCommande,
        OrderStatus statut,
        List<OrderLineResponse> lignes
) {
}