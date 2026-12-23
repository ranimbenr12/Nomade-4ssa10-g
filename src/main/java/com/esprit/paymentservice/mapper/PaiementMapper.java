package com.esprit.paymentservice.mapper;

import com.esprit.paymentservice.dto.FactureResponse;
import com.esprit.paymentservice.dto.PaiementRequest;
import com.esprit.paymentservice.dto.PaiementResponse;
import com.esprit.paymentservice.entity.Facture;
import com.esprit.paymentservice.entity.Paiement;

public final class PaiementMapper {

    private PaiementMapper() {}

    public static Paiement toEntity(PaiementRequest request) {
        Paiement paiement = new Paiement();
        paiement.setClientId(request.clientId());
        paiement.setServiceType(request.serviceType());
        paiement.setReferenceId(request.referenceId());
        paiement.setMontant(request.montant());
        paiement.setMoyen(request.moyen());
        return paiement;
    }

    public static PaiementResponse toResponse(Paiement paiement) {
        return new PaiementResponse(
                paiement.getId(),
                paiement.getClientId(),
                paiement.getServiceType(),
                paiement.getReferenceId(),
                paiement.getMontant(),
                paiement.getTotalRembourse(),
                paiement.getSoldeRestant(),
                paiement.getMoyen(),
                paiement.getStatut(),
                paiement.getDateCreation()
        );
    }

    public static FactureResponse toFactureResponse(Facture facture) {
        return new FactureResponse(
                facture.getId(),
                facture.getNumero(),
                facture.getMontant(),
                facture.getDateEmission(),
                facture.getPaiement().getId()
        );
    }
}