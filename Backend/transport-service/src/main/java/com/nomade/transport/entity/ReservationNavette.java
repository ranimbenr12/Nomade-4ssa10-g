package com.nomade.transport.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservation_navette")
public class ReservationNavette extends ReservationTransport {

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "navette_id")
    private Navette navette;

    @Column(nullable = false)
    private LocalDateTime dateHeure;

    private String numeroVol;

    @Column(nullable = false)
    private int nombrePassagers;

    @Override
    public BigDecimal calculerMontant() {
        return navette.getPrixParPersonne().multiply(BigDecimal.valueOf(nombrePassagers));
    }

    public Navette getNavette() { return navette; }
    public void setNavette(Navette navette) { this.navette = navette; }
    public LocalDateTime getDateHeure() { return dateHeure; }
    public void setDateHeure(LocalDateTime dateHeure) { this.dateHeure = dateHeure; }
    public String getNumeroVol() { return numeroVol; }
    public void setNumeroVol(String numeroVol) { this.numeroVol = numeroVol; }
    public int getNombrePassagers() { return nombrePassagers; }
    public void setNombrePassagers(int nombrePassagers) { this.nombrePassagers = nombrePassagers; }
}
