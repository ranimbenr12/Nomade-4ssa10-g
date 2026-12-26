package com.nomade.transport.messaging;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Communication ASYNCHRONE (RabbitMQ), même principe que Booking et Payment :
 * une queue durable, des messages texte.
 * - transportQueue : Transport publie (« Transport réservé … montant X »), Payment pourra écouter.
 * On ne touche pas à reservationQueue / paymentQueue : si Transport écoutait la même queue que Payment,
 * RabbitMQ répartirait les messages entre les deux et Payment en perdrait.
 */
@Configuration
public class RabbitMQConfig {

    public static final String TRANSPORT_QUEUE = "transportQueue";

    @Bean
    public Queue transportQueue() {
        return new Queue(TRANSPORT_QUEUE, true);
    }
}
