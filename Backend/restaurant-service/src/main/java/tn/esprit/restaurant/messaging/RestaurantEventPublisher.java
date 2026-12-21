package tn.esprit.restaurant.messaging;

import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tn.esprit.restaurant.config.RabbitConfig;
import tn.esprit.restaurant.entity.reservation.TableReservation;
import tn.esprit.restaurant.entity.restaurant.Restaurant;
import tn.esprit.restaurant.entity.roomservice.OrderLine;
import tn.esprit.restaurant.entity.roomservice.RoomServiceOrder;
import tn.esprit.restaurant.messaging.event.RoomServiceOrderedEvent;
import tn.esprit.restaurant.messaging.event.TableReservedEvent;

/**
 * Publie les événements du Restaurant Service sur RabbitMQ.
 * L'événement est construit pendant la transaction, mais envoyé seulement APRÈS le commit.
 * Si RabbitMQ est indisponible, on log un WARN et l'API continue de fonctionner.
 */
@Component
public class RestaurantEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(RestaurantEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public RestaurantEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publierTableReserved(TableReservation r) {
        Restaurant resto = r.getRestaurant();
        TableReservedEvent event = new TableReservedEvent(UUID.randomUUID(), r.getId(), resto.getId(), resto.getNom(),
                resto.getHotelId(), r.getClientId(), r.getSejourId(), r.getTypeClient().name(), r.getDate(),
                r.getHeure(), r.getNbPersonnes(), r.getMontantEstime(), Instant.now());
        envoyerApresCommit(RabbitConfig.TABLE_RESERVED_KEY, event);
    }

    public void publierRoomServiceOrdered(RoomServiceOrder o) {
        Restaurant resto = o.getRestaurant();
        int nbArticles = o.getLignes().stream().mapToInt(OrderLine::getQuantite).sum();
        RoomServiceOrderedEvent event = new RoomServiceOrderedEvent(UUID.randomUUID(), o.getId(), resto.getId(),
                resto.getNom(), resto.getHotelId(), o.getClientId(), o.getSejourId(), o.getNumeroChambre(),
                nbArticles, o.getTotal(), Instant.now());
        envoyerApresCommit(RabbitConfig.ROOM_SERVICE_ORDERED_KEY, event);
    }

    private void envoyerApresCommit(String routingKey, Object event) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    envoyer(routingKey, event);
                }
            });
        } else {
            envoyer(routingKey, event);
        }
    }

    private void envoyer(String routingKey, Object event) {
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.RESTAURANT_EXCHANGE, routingKey, event);
            log.info("Événement publié sur {} : {}", routingKey, event);
        } catch (AmqpException e) {
            log.warn("RabbitMQ indisponible, événement {} non publié : {}", routingKey, e.getMessage());
        }
    }
}