package tn.esprit.restaurant.client.booking;

import java.time.LocalDate;
import java.util.UUID;

public record SejourActifResponse(
        UUID id,
        UUID clientId,
        UUID hotelId,
        LocalDate dateDebut,
        LocalDate dateFin,
        String statut
) {
    /** Renvoyé par le repli quand Booking répond 404 : le client n'a pas de séjour en cours */
    public static final SejourActifResponse AUCUN_SEJOUR = new SejourActifResponse(null, null, null, null, null, null);

    public boolean existe() {
        return id != null;
    }
}