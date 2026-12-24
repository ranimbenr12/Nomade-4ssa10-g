package tn.esprit.hotel.booking.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PaiementDto(UUID id, UUID reservationId, String service, BigDecimal montant,
                          String methode, String statut,
                          LocalDateTime dateCreation, LocalDateTime datePaiement) {
}