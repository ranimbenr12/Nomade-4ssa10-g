package tn.esprit.hotel.booking.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.hotel.booking.config.RabbitMQConfig;
import tn.esprit.hotel.booking.service.ReservationService;

import java.util.UUID;

@Service
public class PaymentConsumer {

    private final ReservationService reservationService;

    public PaymentConsumer(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @RabbitListener(queues = RabbitMQConfig.PAYMENT_QUEUE)
    public void recevoirPaiement(String reservationId) {
        System.out.println("===========================");
        System.out.println("   PAIEMENT REÇU");
        System.out.println("===========================");
        System.out.println("Message reçu : [" + reservationId + "]");
        System.out.println("===========================");

        try {
            String id = reservationId.trim().replace("\"", "");
            reservationService.confirmerApresPaiement(UUID.fromString(id));
            System.out.println("Réservation confirmée : " + id);
        } catch (Exception e) {
            System.out.println("Erreur, message ignoré : " + e.getMessage());
        }
    }
}