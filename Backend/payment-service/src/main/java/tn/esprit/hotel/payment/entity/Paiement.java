package tn.esprit.hotel.payment.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.esprit.hotel.payment.enums.StatutPaiement;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // lien par id vers la réservation du service concerné (pas de clé étrangère)
    private UUID reservationId;

    // service d'origine : BOOKING, ACTIVITY, RESTAURANT...
    private String service;

    @Column(precision = 10, scale = 2)
    private BigDecimal montant;

    // CARTE, ESPECES, VIREMENT...
    private String methode;

    @Enumerated(EnumType.STRING)
    private StatutPaiement statut = StatutPaiement.EN_ATTENTE;

    private LocalDateTime dateCreation;
    private LocalDateTime datePaiement;

    @PrePersist
    void avantCreation() {
        dateCreation = LocalDateTime.now();
    }
}
