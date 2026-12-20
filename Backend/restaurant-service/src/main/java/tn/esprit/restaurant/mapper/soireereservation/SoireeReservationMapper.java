package tn.esprit.restaurant.mapper.soireereservation;

import java.math.BigDecimal;
import tn.esprit.restaurant.dto.soireereservation.SoireeReservationRequest;
import tn.esprit.restaurant.dto.soireereservation.SoireeReservationResponse;
import tn.esprit.restaurant.entity.reservation.TypeClient;
import tn.esprit.restaurant.entity.soiree.SoireeTheme;
import tn.esprit.restaurant.entity.soireereservation.SoireeReservation;

public final class SoireeReservationMapper {

    private SoireeReservationMapper() {
    }

    public static void updateEntity(SoireeReservation r, SoireeReservationRequest q, SoireeTheme soiree,
                                    BigDecimal montant) {
        r.setSoiree(soiree);
        r.setClientId(q.clientId());
        // un passager n'a pas de séjour dans cet hôtel
        r.setSejourId(q.typeClient() == TypeClient.RESIDENT ? q.sejourId() : null);
        r.setTypeClient(q.typeClient());
        r.setNbPlaces(q.nbPlaces());
        r.setMontant(montant);
    }

    public static SoireeReservationResponse toResponse(SoireeReservation r) {
        return new SoireeReservationResponse(r.getId(), r.getSoiree().getId(), r.getSoiree().getTitre(),
                r.getClientId(), r.getSejourId(), r.getTypeClient(), r.getNbPlaces(), r.getMontant(),
                r.getDateReservation(), r.getStatut());
    }
}