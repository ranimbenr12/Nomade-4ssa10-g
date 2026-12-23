package com.esprit.paymentservice.dto;

import com.esprit.paymentservice.enums.MoyenPaiement;
import com.esprit.paymentservice.enums.TypeService;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PaiementRequest(
        @NotNull Long clientId,
        @NotNull TypeService serviceType,
        @NotNull Long referenceId,
        @NotNull @Positive BigDecimal montant,
        @NotNull MoyenPaiement moyen
) {}