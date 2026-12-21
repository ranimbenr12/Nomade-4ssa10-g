package tn.esprit.restaurant.messaging;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tn.esprit.restaurant.config.RabbitConfig;
import tn.esprit.restaurant.messaging.event.ReservationCancelledEvent;
import tn.esprit.restaurant.service.reservation.TableReservationService;
import tn.esprit.restaurant.service.roomservice.RoomServiceOrderService;
import tn.esprit.restaurant.service.soireereservation.SoireeReservationService;

/** Écoute les événements publiés par le Booking Service */
@Component
public class BookingEventListener {

    private static final Logger log = LoggerFactory.getLogger(BookingEventListener.class);

    private final TableReservationService tableReservationService;
    private final RoomServiceOrderService roomServiceOrderService;
    private final SoireeReservationService soireeReservationService;

    public BookingEventListener(TableReservationService tableReservationService,
                                RoomServiceOrderService roomServiceOrderService,
                                SoireeReservationService soireeReservationService) {
        this.tableReservationService = tableReservationService;
        this.roomServiceOrderService = roomServiceOrderService;
        this.soireeReservationService = soireeReservationService;
    }

    /** Séjour annulé dans Booking → on annule tout ce qui est lié à ce séjour côté restaurant */
    @RabbitListener(queues = RabbitConfig.RESERVATION_CANCELLED_QUEUE)
    public void onReservationCancelled(ReservationCancelledEvent event) {
        if (event.reservationId() == null) {
            log.warn("ReservationCancelled ignoré : reservationId absent ({})", event);
            return;
        }
        UUID sejourId = event.reservationId();
        int tables = tableReservationService.annulerParSejour(sejourId);
        int commandes = roomServiceOrderService.annulerParSejour(sejourId);
        int soirees = soireeReservationService.annulerParSejour(sejourId);
        log.info("ReservationCancelled reçu (séjour {}) : {} table(s), {} commande(s) room service, {} réservation(s) de soirée annulée(s)",
                sejourId, tables, commandes, soirees);
    }
}