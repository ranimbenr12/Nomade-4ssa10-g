package com.nomade.transport.client;

import com.nomade.transport.exception.ResourceNotFoundException;
import com.nomade.transport.exception.ServiceIndisponibleException;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Enveloppe l'appel Feign et traduit les erreurs de Booking en erreurs du contrat Transport :
 * - Booking répond 404               -> 404 « Réservation d'hôtel introuvable »
 * - Booking arrêté / absent d'Eureka -> 503 « Booking indisponible »
 */
@Component
public class BookingGateway {

    private static final Logger log = LoggerFactory.getLogger(BookingGateway.class);

    private final BookingClient bookingClient;

    public BookingGateway(BookingClient bookingClient) {
        this.bookingClient = bookingClient;
    }

    public StayInfo sejour(UUID reservationHotelId) {
        try {
            StayInfo info = bookingClient.stayInfo(reservationHotelId);
            log.info("[OpenFeign] Booking a répondu : séjour {} à {} ({}) du {} au {}",
                    info.reservationId(), info.hotelNom(), info.hotelVille(), info.dateDebut(), info.dateFin());
            return info;
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Réservation d'hôtel introuvable dans Booking : " + reservationHotelId);
        } catch (FeignException e) {
            log.warn("[OpenFeign] Appel à Booking en échec ({}) : {}", e.status(), e.getMessage());
            throw new ServiceIndisponibleException("Booking Service indisponible, réessayez plus tard");
        }
    }
}
