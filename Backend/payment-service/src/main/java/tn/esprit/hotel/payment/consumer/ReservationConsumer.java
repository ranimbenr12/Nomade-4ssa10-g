package tn.esprit.hotel.payment.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.hotel.payment.config.RabbitMQConfig;
import tn.esprit.hotel.payment.service.PaiementService;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Écoute les messages texte publiés par Booking dans reservationQueue :
 * "Nouvelle réservation : <id> | chambre 101 | du ... au ... | montant 600"
 * "Réservation annulée : <id>"
 * "Réservation confirmée : <id>"
 */
@Service
public class ReservationConsumer {

    private static final String NOUVELLE = "Nouvelle réservation";
    private static final String ANNULEE = "Réservation annulée";

    private final PaiementService paiementService;

    public ReservationConsumer(PaiementService paiementService) {
        this.paiementService = paiementService;
    }

    @RabbitListener(queues = RabbitMQConfig.RESERVATION_QUEUE)
    public void recevoirNotification(String message) {
        System.out.println("===========================");
        System.out.println("   NOTIFICATION BOOKING");
        System.out.println("===========================");
        System.out.println(message);
        System.out.println("===========================");

        try {
            if (message.startsWith(NOUVELLE)) {
                UUID reservationId = extraireId(message);
                BigDecimal montant = extraireMontant(message);
                paiementService.creerDepuisReservation(reservationId, montant);
            } else if (message.startsWith(ANNULEE)) {
                paiementService.annulerPourReservation(extraireId(message));
            }
            // "Réservation confirmée" : simple information, rien à faire
        } catch (Exception e) {
            System.out.println("Erreur, message ignoré : " + e.getMessage());
        }
    }

    // l'id est entre ":" et le premier "|" (ou la fin du message)
    private UUID extraireId(String message) {
        String apresDeuxPoints = message.substring(message.indexOf(':') + 1);
        String id = apresDeuxPoints.split("\\|")[0].trim();
        return UUID.fromString(id);
    }

    // cherche la partie "montant 600"
    private BigDecimal extraireMontant(String message) {
        for (String partie : message.split("\\|")) {
            String p = partie.trim();
            if (p.startsWith("montant")) {
                return new BigDecimal(p.substring("montant".length()).trim());
            }
        }
        throw new IllegalArgumentException("Montant absent du message");
    }
}
