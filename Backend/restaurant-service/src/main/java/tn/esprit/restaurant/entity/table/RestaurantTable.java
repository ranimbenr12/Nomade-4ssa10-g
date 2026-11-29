package tn.esprit.restaurant.entity.table;

import jakarta.persistence.*;
import tn.esprit.restaurant.entity.restaurant.Restaurant;

@Entity
@Table(name = "restaurant_tables",
        uniqueConstraints = @UniqueConstraint(columnNames = {"restaurant_id", "numero"}))
public class RestaurantTable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;

    private int numero;

    private int capacite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TableStatus statut = TableStatus.LIBRE;

    public RestaurantTable() {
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

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public int getCapacite() {
        return capacite;
    }

    public void setCapacite(int capacite) {
        this.capacite = capacite;
    }

    public TableStatus getStatut() {
        return statut;
    }

    public void setStatut(TableStatus statut) {
        this.statut = statut;
    }
}