package tn.esprit.restaurant.mapper.avis;

import tn.esprit.restaurant.dto.avis.AvisResponse;
import tn.esprit.restaurant.entity.avis.Avis;

public final class AvisMapper {

    private AvisMapper() {
    }

    public static AvisResponse toResponse(Avis a) {
        return new AvisResponse(a.getId(), a.getRestaurant().getId(), a.getClientId(),
                a.getNote(), a.getCommentaire(), a.getDate());
    }
}