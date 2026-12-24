package tn.esprit.hotel.payment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.hotel.payment.dto.PaiementRequest;
import tn.esprit.hotel.payment.dto.PaiementResponse;
import tn.esprit.hotel.payment.entity.Paiement;
import tn.esprit.hotel.payment.enums.StatutPaiement;
import tn.esprit.hotel.payment.exception.ConflictException;
import tn.esprit.hotel.payment.exception.ResourceNotFoundException;
import tn.esprit.hotel.payment.producer.PaymentProducer;
import tn.esprit.hotel.payment.repository.PaiementRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PaiementService {

    private final PaiementRepository paiementRepository;
    private final PaymentProducer paymentProducer;

    // ---------- appelé par RabbitMQ (ReservationConsumer) ----------

    // nouvelle réservation reçue de Booking → paiement EN_ATTENTE
    public void creerDepuisReservation(UUID reservationId, BigDecimal montant) {
        if (paiementRepository.existsByReservationId(reservationId)) {
            System.out.println("Paiement déjà créé pour la réservation " + reservationId);
            return;
        }
        Paiement paiement = new Paiement();
        paiement.setReservationId(reservationId);
        paiement.setService("BOOKING");
        paiement.setMontant(montant);
        paiement.setStatut(StatutPaiement.EN_ATTENTE);
        Paiement saved = paiementRepository.save(paiement);
        System.out.println("Paiement EN_ATTENTE créé : " + saved.getId() + " (" + montant + ")");
    }

    // réservation annulée dans Booking → paiement annulé ou remboursé
    public void annulerPourReservation(UUID reservationId) {
        for (Paiement p : paiementRepository.findByReservationId(reservationId)) {
            if (p.getStatut() == StatutPaiement.EN_ATTENTE) {
                p.setStatut(StatutPaiement.ANNULE);
                System.out.println("Paiement annulé : " + p.getId());
            } else if (p.getStatut() == StatutPaiement.PAYE) {
                p.setStatut(StatutPaiement.REMBOURSE);
                System.out.println("Paiement remboursé : " + p.getId());
            }
        }
    }

    // ---------- appelé par le contrôleur REST ----------

    // création manuelle (si le message de Booking n'a pas été reçu)
    public PaiementResponse creer(PaiementRequest request) {
        Paiement paiement = new Paiement();
        paiement.setReservationId(request.reservationId());
        paiement.setMontant(request.montant());
        paiement.setService(request.service() != null ? request.service() : "BOOKING");
        paiement.setMethode(request.methode());
        paiement.setStatut(StatutPaiement.EN_ATTENTE);
        return PaiementResponse.from(paiementRepository.save(paiement));
    }

    // le client paie → PAYE + message à Booking dans paymentQueue
    public PaiementResponse payer(UUID id, String methode) {
        Paiement paiement = chercher(id);
        if (paiement.getStatut() != StatutPaiement.EN_ATTENTE) {
            throw new ConflictException("Seul un paiement EN_ATTENTE peut être payé (statut actuel : "
                    + paiement.getStatut() + ")");
        }
        paiement.setStatut(StatutPaiement.PAYE);
        paiement.setMethode(methode != null ? methode : "CARTE");
        paiement.setDatePaiement(LocalDateTime.now());

        // publication asynchrone : Booking confirme la réservation
        paymentProducer.envoyerPaiementReussi(paiement.getReservationId().toString());
        return PaiementResponse.from(paiement);
    }

    public PaiementResponse echouer(UUID id) {
        Paiement paiement = chercher(id);
        if (paiement.getStatut() != StatutPaiement.EN_ATTENTE) {
            throw new ConflictException("Seul un paiement EN_ATTENTE peut échouer");
        }
        paiement.setStatut(StatutPaiement.ECHOUE);
        return PaiementResponse.from(paiement);
    }

    @Transactional(readOnly = true)
    public List<PaiementResponse> lister(UUID reservationId) {
        List<Paiement> paiements = (reservationId != null)
                ? paiementRepository.findByReservationId(reservationId)
                : paiementRepository.findAll();
        return paiements.stream().map(PaiementResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public PaiementResponse trouver(UUID id) {
        return PaiementResponse.from(chercher(id));
    }

    private Paiement chercher(UUID id) {
        return paiementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement introuvable : " + id));
    }
}
