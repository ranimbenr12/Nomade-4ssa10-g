package tn.esprit.hotel.payment.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Mêmes queues que dans Booking (mêmes noms, mêmes paramètres) :
 * - reservationQueue : Booking publie, Payment écoute
 * - paymentQueue     : Payment publie, Booking écoute
 */
@Configuration
public class RabbitMQConfig {

    public static final String RESERVATION_QUEUE = "reservationQueue";
    public static final String PAYMENT_QUEUE = "paymentQueue";

    @Bean
    public Queue reservationQueue() {
        return new Queue(RESERVATION_QUEUE, true);
    }

    @Bean
    public Queue paymentQueue() {
        return new Queue(PAYMENT_QUEUE, true);
    }
}
