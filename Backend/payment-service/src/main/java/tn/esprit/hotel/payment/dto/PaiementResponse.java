package tn.esprit.hotel.payment.dto;

import tn.esprit.hotel.payment.entity.Paiement;
import tn.esprit.hotel.payment.enums.StatutPaiement;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record PaiementResponse(
        UUID id,
        UUID reservationId,
        String service,
        BigDecimal montant,
        String methode,
        StatutPaiement statut,
        LocalDateTime dateCreation,
        LocalDateTime datePaiement) {

    public static PaiementResponse from(Paiement p) {
        return new PaiementResponse(p.getId(), p.getReservationId(), p.getService(), p.getMontant(),
                p.getMethode(), p.getStatut(), p.getDateCreation(), p.getDatePaiement());
    }
}
