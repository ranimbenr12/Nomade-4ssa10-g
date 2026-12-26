package com.nomade.transport.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Publie les événements Transport dans transportQueue (TransportBooked / annulation).
 * Le message part APRÈS le commit en base : on n'annonce jamais une réservation qui n'a pas été enregistrée.
 * Si RabbitMQ est arrêté, la confirmation réussit quand même (le message est seulement logué) :
 * c'est l'intérêt de l'asynchrone, les services ne dépendent pas les uns des autres en temps réel.
 */
@Service
public class TransportProducer {

    private static final Logger log = LoggerFactory.getLogger(TransportProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public TransportProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyerNotification(String message) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    publier(message);
                }
            });
        } else {
            publier(message);
        }
    }

    private void publier(String message) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.TRANSPORT_QUEUE, message);
            log.info("[RabbitMQ] Notification envoyée dans {} : {}", RabbitMQConfig.TRANSPORT_QUEUE, message);
        } catch (AmqpException e) {
            log.warn("[RabbitMQ] Indisponible, notification non envoyée : {} ({})", message, e.getMessage());
        }
    }
}
