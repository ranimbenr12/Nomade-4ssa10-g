package tn.esprit.restaurant.client.booking;

import feign.FeignException;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * Appelé quand l'appel à Booking échoue.
 * - 404 de Booking  : le client n'a pas de séjour → AUCUN_SEJOUR (→ 403 côté restaurant)
 * - autre problème (service arrêté, absent d'Eureka, trop lent, 5xx) → null (→ 503 côté restaurant)
 */
@Component
public class BookingClientFallbackFactory implements FallbackFactory<BookingClient> {

    private static final Logger log = LoggerFactory.getLogger(BookingClientFallbackFactory.class);

    @Override
    public BookingClient create(Throwable cause) {
        return new BookingClient() {
            @Override
            public SejourActifResponse getSejourActif(UUID clientId, UUID hotelId) {
                if (cause instanceof FeignException.NotFound) {
                    return SejourActifResponse.AUCUN_SEJOUR;
                }
                log.warn("Booking Service indisponible ({}): {}", cause.getClass().getSimpleName(), cause.getMessage());
                return null;
            }
        };
    }
}