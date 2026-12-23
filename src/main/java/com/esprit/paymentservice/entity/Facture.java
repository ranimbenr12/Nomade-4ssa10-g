package com.esprit.paymentservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "factures")
@Getter
@Setter
@NoArgsConstructor
public class Facture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String numero;

    @Column(precision = 10, scale = 2)
    private BigDecimal montant;

    private LocalDateTime dateEmission = LocalDateTime.now();

    @OneToOne(optional = false)
    @JoinColumn(name = "paiement_id", unique = true)
    private Paiement paiement;
}