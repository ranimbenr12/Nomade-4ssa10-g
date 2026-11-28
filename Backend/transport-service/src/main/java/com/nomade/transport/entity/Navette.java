package com.nomade.transport.entity;

import com.nomade.transport.enums.Aeroport;
import com.nomade.transport.enums.Direction;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "navette")
public class Navette {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Transporteur partenaire (id externe -> User Service). */
    @Column(nullable = false)
    private Long partenaireId;

    /** Hôtel desservi (id externe -> Booking Service). */
    @Column(nullable = false)
    private Long hotelId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Aeroport aeroport;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Direction direction;

    private int capacite;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal prixParPersonne;

    private boolean active = true;

    /** placesRestantes(dateHeure) : calculé dans NavetteService à partir des réservations existantes. */
    public int placesRestantes(int placesDejaReservees) {
        return Math.max(capacite - placesDejaReservees, 0);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPartenaireId() { return partenaireId; }
    public void setPartenaireId(Long partenaireId) { this.partenaireId = partenaireId; }
    public Long getHotelId() { return hotelId; }
    public void setHotelId(Long hotelId) { this.hotelId = hotelId; }
    public Aeroport getAeroport() { return aeroport; }
    public void setAeroport(Aeroport aeroport) { this.aeroport = aeroport; }
    public Direction getDirection() { return direction; }
    public void setDirection(Direction direction) { this.direction = direction; }
    public int getCapacite() { return capacite; }
    public void setCapacite(int capacite) { this.capacite = capacite; }
    public BigDecimal getPrixParPersonne() { return prixParPersonne; }
    public void setPrixParPersonne(BigDecimal prixParPersonne) { this.prixParPersonne = prixParPersonne; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
