package tn.esprit.hotel.payment.producer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import tn.esprit.hotel.payment.config.RabbitMQConfig;

@Service
public class PaymentProducer {

    private final RabbitTemplate rabbitTemplate;

    public PaymentProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    // envoie l'id de la réservation payée : Booking la passe à CONFIRMEE
    public void envoyerPaiementReussi(String reservationId) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.PAYMENT_QUEUE, reservationId);
        System.out.println("Paiement envoyé à RabbitMQ pour la réservation : " + reservationId);
    }
}