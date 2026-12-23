package com.esprit.paymentservice.dto;

import com.esprit.paymentservice.enums.MoyenPaiement;
import com.esprit.paymentservice.enums.StatutPaiement;
import com.esprit.paymentservice.enums.TypeService;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaiementResponse(
        Long id,
        Long clientId,
        TypeService serviceType,
        Long referenceId,
        BigDecimal montant,
        BigDecimal totalRembourse,
        BigDecimal soldeRestant,
        MoyenPaiement moyen,
        StatutPaiement statut,
        LocalDateTime dateCreation
) {}