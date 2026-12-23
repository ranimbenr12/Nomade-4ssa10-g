package com.esprit.paymentservice.entity;

import com.esprit.paymentservice.enums.MoyenPaiement;
import com.esprit.paymentservice.enums.StatutPaiement;
import com.esprit.paymentservice.enums.TypeService;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "paiements")
@Getter
@Setter
@NoArgsConstructor
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Référence vers le User Service
    private Long clientId;

    @Enumerated(EnumType.STRING)
    private TypeService serviceType;

    // Id de la réservation, de l'événement... dans le service demandeur (pas de clé étrangère)
    private Long referenceId;

    @Column(precision = 10, scale = 2)
    private BigDecimal montant;

    @Enumerated(EnumType.STRING)
    private MoyenPaiement moyen;

    @Enumerated(EnumType.STRING)
    private StatutPaiement statut = StatutPaiement.EN_ATTENTE;

    private LocalDateTime dateCreation = LocalDateTime.now();

    @OneToOne(mappedBy = "paiement", cascade = CascadeType.ALL)
    private Facture facture;

    @OneToMany(mappedBy = "paiement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Remboursement> remboursements = new ArrayList<>();

    public BigDecimal getTotalRembourse() {
        return remboursements.stream()
                .map(Remboursement::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getSoldeRestant() {
        return montant.subtract(getTotalRembourse());
    }
}