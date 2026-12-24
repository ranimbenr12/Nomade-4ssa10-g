package tn.esprit.hotel.booking.producer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import tn.esprit.hotel.booking.config.RabbitMQConfig;

@Service
public class ReservationProducer {

    private final RabbitTemplate rabbitTemplate;

    public ReservationProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyerNotification(String message) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.RESERVATION_QUEUE, message);
        System.out.println("Notification envoyée à RabbitMQ : " + message);
    }
}