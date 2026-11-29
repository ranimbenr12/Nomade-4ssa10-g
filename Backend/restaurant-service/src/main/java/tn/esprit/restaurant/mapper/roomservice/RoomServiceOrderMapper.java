package tn.esprit.restaurant.mapper.roomservice;

import java.util.List;
import tn.esprit.restaurant.dto.roomservice.OrderLineResponse;
import tn.esprit.restaurant.dto.roomservice.RoomServiceOrderResponse;
import tn.esprit.restaurant.entity.roomservice.OrderLine;
import tn.esprit.restaurant.entity.roomservice.RoomServiceOrder;

public final class RoomServiceOrderMapper {

    private RoomServiceOrderMapper() {
    }

    public static RoomServiceOrderResponse toResponse(RoomServiceOrder o) {
        List<OrderLineResponse> lignes = o.getLignes().stream().map(RoomServiceOrderMapper::toLineResponse).toList();
        return new RoomServiceOrderResponse(o.getId(), o.getRestaurant().getId(), o.getClientId(), o.getSejourId(),
                o.getNumeroChambre(), o.getTotal(), o.getDateCommande(), o.getStatut(), lignes);
    }

    private static OrderLineResponse toLineResponse(OrderLine l) {
        return new OrderLineResponse(l.getId(), l.getPlat().getId(), l.getPlat().getNom(),
                l.getQuantite(), l.getPrixUnitaire());
    }
}