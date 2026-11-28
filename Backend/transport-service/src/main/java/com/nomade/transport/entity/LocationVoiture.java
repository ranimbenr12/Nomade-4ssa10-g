package com.nomade.transport.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "location_voiture")
public class LocationVoiture extends ReservationTransport {

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "vehicule_id")
    private Vehicule vehicule;

    /** Réservation d'hôtel liée (id externe -> Booking Service), optionnelle. */
    private Long reservationHotelId;

    @Column(nullable = false)
    private LocalDate dateDebut;

    @Column(nullable = false)
    private LocalDate dateFin;

    private String lieuPrise;
    private String lieuRetour;

    /** Nombre de jours facturés (minimum 1). */
    public long nombreJours() {
        long jours = ChronoUnit.DAYS.between(dateDebut, dateFin);
        return Math.max(jours, 1);
    }

    @Override
    public BigDecimal calculerMontant() {
        return vehicule.getPrixParJour().multiply(BigDecimal.valueOf(nombreJours()));
    }

    public Vehicule getVehicule() { return vehicule; }
    public void setVehicule(Vehicule vehicule) { this.vehicule = vehicule; }
    public Long getReservationHotelId() { return reservationHotelId; }
    public void setReservationHotelId(Long reservationHotelId) { this.reservationHotelId = reservationHotelId; }
    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }
    public String getLieuPrise() { return lieuPrise; }
    public void setLieuPrise(String lieuPrise) { this.lieuPrise = lieuPrise; }
    public String getLieuRetour() { return lieuRetour; }
    public void setLieuRetour(String lieuRetour) { this.lieuRetour = lieuRetour; }
}
