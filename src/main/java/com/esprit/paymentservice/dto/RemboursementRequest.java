package com.esprit.paymentservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record RemboursementRequest(
        @NotNull @Positive BigDecimal montant,
        @NotBlank String motif
) {}