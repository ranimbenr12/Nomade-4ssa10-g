package tn.esprit.restaurant.mapper.soiree;

import tn.esprit.restaurant.dto.soiree.SoireeThemeRequest;
import tn.esprit.restaurant.dto.soiree.SoireeThemeResponse;
import tn.esprit.restaurant.entity.restaurant.Restaurant;
import tn.esprit.restaurant.entity.soiree.SoireeTheme;

public final class SoireeThemeMapper {

    private SoireeThemeMapper() {
    }

    /** Les places restantes sont gérées par le service (création / modification du total) */
    public static void updateEntity(SoireeTheme s, SoireeThemeRequest q, Restaurant restaurant) {
        s.setRestaurant(restaurant);
        s.setTitre(q.titre().trim());
        s.setTheme(q.theme().trim());
        s.setDateHeure(q.dateHeure());
        s.setPrixParPersonne(q.prixParPersonne());
        s.setPlacesTotal(q.placesTotal());
    }

    public static SoireeThemeResponse toResponse(SoireeTheme s) {
        return new SoireeThemeResponse(s.getId(), s.getRestaurant().getId(), s.getTitre(), s.getTheme(),
                s.getDateHeure(), s.getPrixParPersonne(), s.getPlacesTotal(), s.getPlacesRestantes());
    }
}