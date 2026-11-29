package tn.esprit.restaurant.mapper.plat;

import tn.esprit.restaurant.dto.plat.PlatRequest;
import tn.esprit.restaurant.dto.plat.PlatResponse;
import tn.esprit.restaurant.entity.menu.Menu;
import tn.esprit.restaurant.entity.plat.Plat;

public final class PlatMapper {

    private PlatMapper() {
    }

    public static Plat toEntity(PlatRequest request, Menu menu) {
        Plat plat = new Plat();
        updateEntity(plat, request, menu);
        return plat;
    }

    public static void updateEntity(Plat p, PlatRequest q, Menu menu) {
        p.setMenu(menu);
        p.setNom(q.nom().trim());
        p.setDescription(q.description());
        p.setPrix(q.prix());
        p.setCategorie(q.categorie());
        p.setAllergenes(q.allergenes());
        p.setDisponible(q.disponible() == null || q.disponible());
    }

    public static PlatResponse toResponse(Plat p) {
        return new PlatResponse(p.getId(), p.getMenu().getId(), p.getNom(), p.getDescription(),
                p.getPrix(), p.getCategorie(), p.getAllergenes(), p.isDisponible());
    }
}