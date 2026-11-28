package com.nomade.transport.entity;

import com.nomade.transport.enums.StatutReservation;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Classe mère abstraite (@MappedSuperclass) : LocationVoiture et ReservationNavette
 * héritent de ses colonnes, chacune dans sa propre table.
 * clientId référence un utilisateur du User Service (id externe, pas de clé étrangère).
 */
@MappedSuperclass
public abstract class ReservationTransport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;

    @Column(nullable = false)
    protected Long clientId;

    @Column(precision = 10, scale = 2)
    protected BigDecimal montantTotal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    protected StatutReservation statut = StatutReservation.EN_ATTENTE;

    @Column(nullable = false, updatable = false)
    protected LocalDateTime dateCreation;

    @PrePersist
    protected void onCreate() {
        if (dateCreation == null) {
            dateCreation = LocalDateTime.now();
        }
        if (statut == null) {
            statut = StatutReservation.EN_ATTENTE;
        }
        montantTotal = calculerMontant();
    }

    public void confirmer() {
        if (statut != StatutReservation.EN_ATTENTE) {
            throw new IllegalStateException("Seule une réservation EN_ATTENTE peut être confirmée (statut actuel : " + statut + ")");
        }
        statut = StatutReservation.CONFIRMEE;
    }

    public void annuler() {
        if (statut == StatutReservation.ANNULEE || statut == StatutReservation.TERMINEE) {
            throw new IllegalStateException("Impossible d'annuler une réservation " + statut);
        }
        statut = StatutReservation.ANNULEE;
    }

    public abstract BigDecimal calculerMontant();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }
    public BigDecimal getMontantTotal() { return montantTotal; }
    public void setMontantTotal(BigDecimal montantTotal) { this.montantTotal = montantTotal; }
    public StatutReservation getStatut() { return statut; }
    public void setStatut(StatutReservation statut) { this.statut = statut; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
}
