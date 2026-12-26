package com.nomade.transport.client;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Copie côté Transport du StayInfoResponse de Booking
 * (GET /api/reservations/{id}/stay-info) : mêmes noms de champs, pour que Jackson les remplisse.
 */
public record StayInfo(UUID reservationId, UUID clientId, UUID hotelId,
                       String hotelNom, String hotelAdresse, String hotelVille,
                       LocalDate dateDebut, LocalDate dateFin, int nbPersonnes) {
}
