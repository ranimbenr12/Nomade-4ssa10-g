package tn.esprit.restaurant.mapper.reservation;

import java.math.BigDecimal;
import tn.esprit.restaurant.dto.reservation.TableReservationRequest;
import tn.esprit.restaurant.dto.reservation.TableReservationResponse;
import tn.esprit.restaurant.entity.reservation.TableReservation;
import tn.esprit.restaurant.entity.reservation.TableReservationStatus;
import tn.esprit.restaurant.entity.reservation.TypeClient;
import tn.esprit.restaurant.entity.restaurant.Restaurant;
import tn.esprit.restaurant.entity.table.RestaurantTable;

public final class TableReservationMapper {

    private TableReservationMapper() {
    }

    public static void updateEntity(TableReservation r, TableReservationRequest q, Restaurant restaurant,
                                    RestaurantTable table, BigDecimal montantEstime) {
        r.setRestaurant(restaurant);
        r.setRestaurantTable(table);
        r.setClientId(q.clientId());
        // un passager n'a pas de séjour dans cet hôtel
        r.setSejourId(q.typeClient() == TypeClient.RESIDENT ? q.sejourId() : null);
        r.setTypeClient(q.typeClient());
        r.setDate(q.date());
        r.setHeure(q.heure());
        r.setNbPersonnes(q.nbPersonnes());
        r.setMontantEstime(montantEstime);
        r.setDemandeSpeciale(q.demandeSpeciale());
        r.setStatut(q.statut() != null ? q.statut() : TableReservationStatus.CONFIRMEE);
    }

    public static TableReservationResponse toResponse(TableReservation r) {
        Long tableId = r.getRestaurantTable() != null ? r.getRestaurantTable().getId() : null;
        return new TableReservationResponse(r.getId(), r.getRestaurant().getId(), tableId, r.getClientId(),
                r.getSejourId(), r.getTypeClient(), r.getDate(), r.getHeure(), r.getNbPersonnes(),
                r.getMontantEstime(), r.getDemandeSpeciale(), r.getStatut());
    }
}