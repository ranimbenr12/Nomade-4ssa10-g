package tn.esprit.restaurant.entity.soiree;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import tn.esprit.restaurant.entity.restaurant.Restaurant;

@Entity
@Table(name = "soirees")
public class SoireeTheme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;

    @Column(nullable = false, length = 120)
    private String titre;

    @Column(nullable = false, length = 100)
    private String theme;

    @Column(nullable = false)
    private LocalDateTime dateHeure;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prixParPersonne;

    private int placesTotal;

    private int placesRestantes;

    public SoireeTheme() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public void setRestaurant(Restaurant restaurant) {
        this.restaurant = restaurant;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public LocalDateTime getDateHeure() {
        return dateHeure;
    }

    public void setDateHeure(LocalDateTime dateHeure) {
        this.dateHeure = dateHeure;
    }

    public BigDecimal getPrixParPersonne() {
        return prixParPersonne;
    }

    public void setPrixParPersonne(BigDecimal prixParPersonne) {
        this.prixParPersonne = prixParPersonne;
    }

    public int getPlacesTotal() {
        return placesTotal;
    }

    public void setPlacesTotal(int placesTotal) {
        this.placesTotal = placesTotal;
    }

    public int getPlacesRestantes() {
        return placesRestantes;
    }

    public void setPlacesRestantes(int placesRestantes) {
        this.placesRestantes = placesRestantes;
    }
}