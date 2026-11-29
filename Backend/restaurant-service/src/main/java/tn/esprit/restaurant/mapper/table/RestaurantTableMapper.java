package tn.esprit.restaurant.mapper.table;

import tn.esprit.restaurant.dto.table.RestaurantTableRequest;
import tn.esprit.restaurant.dto.table.RestaurantTableResponse;
import tn.esprit.restaurant.entity.restaurant.Restaurant;
import tn.esprit.restaurant.entity.table.RestaurantTable;
import tn.esprit.restaurant.entity.table.TableStatus;

public final class RestaurantTableMapper {

    private RestaurantTableMapper() {
    }

    public static RestaurantTable toEntity(RestaurantTableRequest request, Restaurant restaurant) {
        RestaurantTable table = new RestaurantTable();
        updateEntity(table, request, restaurant);
        return table;
    }

    public static void updateEntity(RestaurantTable t, RestaurantTableRequest q, Restaurant restaurant) {
        t.setRestaurant(restaurant);
        t.setNumero(q.numero());
        t.setCapacite(q.capacite());
        t.setStatut(q.statut() != null ? q.statut() : TableStatus.LIBRE);
    }

    public static RestaurantTableResponse toResponse(RestaurantTable t) {
        return new RestaurantTableResponse(t.getId(), t.getRestaurant().getId(), t.getNumero(),
                t.getCapacite(), t.getStatut());
    }
}