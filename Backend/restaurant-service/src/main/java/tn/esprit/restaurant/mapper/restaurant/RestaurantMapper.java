package tn.esprit.restaurant.mapper.restaurant;

import java.util.UUID;
import tn.esprit.restaurant.client.booking.SejourActifResponse;
import tn.esprit.restaurant.dto.restaurant.RestaurantRequest;
import tn.esprit.restaurant.dto.restaurant.RestaurantResponse;
import tn.esprit.restaurant.dto.restaurant.ResidentResponse;
import tn.esprit.restaurant.entity.restaurant.Restaurant;
import tn.esprit.restaurant.entity.restaurant.RestaurantStatus;

public final class RestaurantMapper {

    private RestaurantMapper() {
    }

    /** Request → nouvelle entité (création) */
    public static Restaurant toEntity(RestaurantRequest request) {
        Restaurant restaurant = new Restaurant();
        updateEntity(restaurant, request);
        return restaurant;
    }

    /** Copie les données du Request dans une entité existante (création ou modification) */
    public static void updateEntity(Restaurant r, RestaurantRequest q) {
        r.setHotelId(q.hotelId());
        r.setHotelNom(q.hotelNom().trim());
        r.setPrestataireId(q.prestataireId());
        r.setNom(q.nom().trim());
        r.setTypeCuisine(q.typeCuisine().trim());
        r.setEmplacement(q.emplacement().trim());
        r.setPrixMoyenParPersonne(q.prixMoyenParPersonne());
        r.setReductionResidentPourcent(q.reductionResidentPourcent() != null ? q.reductionResidentPourcent() : 0);
        r.setHoraires(q.horaires());
        r.setLivraisonChambreActive(q.livraisonChambreActive() != null && q.livraisonChambreActive());
        r.setStatut(q.statut() != null ? q.statut() : RestaurantStatus.ACTIF);
    }

    /** Entité → Response */
    public static RestaurantResponse toResponse(Restaurant r) {
        return new RestaurantResponse(
                r.getId(), r.getHotelId(), r.getHotelNom(), r.getPrestataireId(), r.getNom(),
                r.getTypeCuisine(), r.getEmplacement(), r.getPrixMoyenParPersonne(),
                r.getReductionResidentPourcent(), r.getHoraires(), r.isLivraisonChambreActive(), r.getStatut());
    }

    /** Réponse "Êtes-vous résident ?" quand Booking a confirmé le séjour */
    public static ResidentResponse toResidentResponse(Restaurant r, UUID clientId, SejourActifResponse sejour) {
        String information = "Le restaurant de l'hôtel " + r.getHotelNom()
                + " (inclus dans votre séjour) reste accessible selon votre formule"
                + " (petit-déjeuner, demi-pension ou pension complète).";
        return new ResidentResponse(r.getId(), r.getNom(), r.getHotelId(), r.getHotelNom(), clientId, true,
                sejour.id(), sejour.dateDebut(), sejour.dateFin(), r.getReductionResidentPourcent(), information);
    }
}