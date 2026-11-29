package tn.esprit.restaurant.mapper.menu;

import tn.esprit.restaurant.dto.menu.MenuRequest;
import tn.esprit.restaurant.dto.menu.MenuResponse;
import tn.esprit.restaurant.entity.menu.Menu;
import tn.esprit.restaurant.entity.restaurant.Restaurant;

public final class MenuMapper {

    private MenuMapper() {
    }

    public static Menu toEntity(MenuRequest request, Restaurant restaurant) {
        Menu menu = new Menu();
        updateEntity(menu, request, restaurant);
        return menu;
    }

    public static void updateEntity(Menu m, MenuRequest q, Restaurant restaurant) {
        m.setRestaurant(restaurant);
        m.setNom(q.nom().trim());
        m.setType(q.type());
        m.setActif(q.actif() == null || q.actif());
    }

    public static MenuResponse toResponse(Menu m) {
        return new MenuResponse(m.getId(), m.getRestaurant().getId(), m.getNom(), m.getType(), m.isActif());
    }
}