package tn.esprit.restaurant.dto.roomservice;

import java.util.UUID;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import tn.esprit.restaurant.entity.roomservice.OrderStatus;

public record RoomServiceOrderResponse(
        Long id,
        Long restaurantId,
        UUID clientId,
        UUID sejourId,
        String numeroChambre,
        BigDecimal total,
        LocalDateTime dateCommande,
        OrderStatus statut,
        List<OrderLineResponse> lignes
) {
}