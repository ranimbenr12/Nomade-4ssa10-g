package tn.esprit.restaurant.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    // ---- Ce que le Restaurant Service PUBLIE ----
    public static final String RESTAURANT_EXCHANGE = "restaurant.events";
    public static final String TABLE_RESERVED_KEY = "restaurant.table-reserved";
    public static final String ROOM_SERVICE_ORDERED_KEY = "restaurant.room-service-ordered";

    // ---- Ce que le Restaurant Service ÉCOUTE (publié par Booking) ----
    public static final String BOOKING_EXCHANGE = "booking.events";
    public static final String RESERVATION_CANCELLED_KEY = "booking.reservation-cancelled";
    public static final String RESERVATION_CANCELLED_QUEUE = "restaurant.reservation-cancelled";

    @Bean
    public TopicExchange restaurantExchange() {
        return new TopicExchange(RESTAURANT_EXCHANGE, true, false);
    }

    @Bean
    public TopicExchange bookingExchange() {
        return new TopicExchange(BOOKING_EXCHANGE, true, false);
    }

    /** File propre au Restaurant Service : elle reçoit les annulations de séjour de Booking */
    @Bean
    public Queue reservationCancelledQueue() {
        return QueueBuilder.durable(RESERVATION_CANCELLED_QUEUE).build();
    }

    @Bean
    public Binding reservationCancelledBinding(Queue reservationCancelledQueue, TopicExchange bookingExchange) {
        return BindingBuilder.bind(reservationCancelledQueue).to(bookingExchange).with(RESERVATION_CANCELLED_KEY);
    }

    /** Messages en JSON ; à la réception, le JSON est converti dans le type du paramètre du listener */
    @Bean
    public MessageConverter jsonMessageConverter() {
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        converter.setAlwaysConvertToInferredType(true);
        return converter;
    }
}