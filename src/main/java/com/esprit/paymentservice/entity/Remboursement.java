package com.esprit.paymentservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "remboursements")
@Getter
@Setter
@NoArgsConstructor
public class Remboursement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(precision = 10, scale = 2)
    private BigDecimal montant;

    private String motif;

    private LocalDateTime dateRemboursement = LocalDateTime.now();

    @ManyToOne(optional = false)
    @JoinColumn(name = "paiement_id")
    private Paiement paiement;
}