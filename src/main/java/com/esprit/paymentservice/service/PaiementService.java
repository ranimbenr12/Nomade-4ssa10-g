package com.esprit.paymentservice.service;

import com.esprit.paymentservice.dto.FactureResponse;
import com.esprit.paymentservice.dto.PaiementRequest;
import com.esprit.paymentservice.dto.PaiementResponse;
import com.esprit.paymentservice.dto.RemboursementRequest;
import com.esprit.paymentservice.entity.Facture;
import com.esprit.paymentservice.entity.Paiement;
import com.esprit.paymentservice.entity.Remboursement;
import com.esprit.paymentservice.enums.StatutPaiement;
import com.esprit.paymentservice.exception.BusinessException;
import com.esprit.paymentservice.exception.ResourceNotFoundException;
import com.esprit.paymentservice.mapper.PaiementMapper;
import com.esprit.paymentservice.repository.PaiementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaiementService {

    private final PaiementRepository paiementRepository;

    @Transactional
    public PaiementResponse initier(PaiementRequest request) {
        Paiement paiement = paiementRepository.save(PaiementMapper.toEntity(request));
        return PaiementMapper.toResponse(paiement);
    }

    @Transactional(readOnly = true)
    public PaiementResponse trouver(Long id) {
        return PaiementMapper.toResponse(chercher(id));
    }

    @Transactional(readOnly = true)
    public List<PaiementResponse> listerParClient(Long clientId) {
        return paiementRepository.findByClientId(clientId).stream()
                .map(PaiementMapper::toResponse)
                .toList();
    }

    @Transactional
    public PaiementResponse confirmer(Long id) {
        Paiement paiement = chercher(id);
        verifierEnAttente(paiement);

        paiement.setStatut(StatutPaiement.REUSSI);

        // Une facture est générée à la confirmation
        Facture facture = new Facture();
        facture.setNumero("FAC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        facture.setMontant(paiement.getMontant());
        facture.setPaiement(paiement);
        paiement.setFacture(facture);

        return PaiementMapper.toResponse(paiementRepository.save(paiement));
    }

    @Transactional
    public PaiementResponse echouer(Long id) {
        Paiement paiement = chercher(id);
        verifierEnAttente(paiement);

        paiement.setStatut(StatutPaiement.ECHOUE);
        return PaiementMapper.toResponse(paiementRepository.save(paiement));
    }

    @Transactional
    public PaiementResponse rembourser(Long id, RemboursementRequest request) {
        Paiement paiement = chercher(id);

        if (paiement.getStatut() != StatutPaiement.REUSSI) {
            throw new BusinessException("Remboursement impossible : le paiement n'est pas REUSSI (statut actuel : "
                    + paiement.getStatut() + ")");
        }
        if (request.montant().compareTo(paiement.getSoldeRestant()) > 0) {
            throw new BusinessException("Montant demandé supérieur au solde restant : " + paiement.getSoldeRestant());
        }

        Remboursement remboursement = new Remboursement();
        remboursement.setMontant(request.montant());
        remboursement.setMotif(request.motif());
        remboursement.setPaiement(paiement);
        paiement.getRemboursements().add(remboursement);

        // Remboursement total : le paiement passe à REMBOURSE
        if (paiement.getSoldeRestant().signum() == 0) {
            paiement.setStatut(StatutPaiement.REMBOURSE);
        }

        return PaiementMapper.toResponse(paiementRepository.save(paiement));
    }

    @Transactional(readOnly = true)
    public FactureResponse trouverFacture(Long paiementId) {
        Paiement paiement = chercher(paiementId);
        if (paiement.getFacture() == null) {
            throw new ResourceNotFoundException("Facture", paiementId);
        }
        return PaiementMapper.toFactureResponse(paiement.getFacture());
    }

    private Paiement chercher(Long id) {
        return paiementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement", id));
    }

    private void verifierEnAttente(Paiement paiement) {
        if (paiement.getStatut() != StatutPaiement.EN_ATTENTE) {
            throw new BusinessException("Seul un paiement EN_ATTENTE peut changer d'état (statut actuel : "
                    + paiement.getStatut() + ")");
        }
    }
}