package com.esprit.paymentservice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FactureResponse(
        Long id,
        String numero,
        BigDecimal montant,
        LocalDateTime dateEmission,
        Long paiementId
) {}