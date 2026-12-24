package tn.esprit.hotel.payment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record PaiementRequest(
        @NotNull UUID reservationId,
        @NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal montant,
        String service,
        String methode) {
}
