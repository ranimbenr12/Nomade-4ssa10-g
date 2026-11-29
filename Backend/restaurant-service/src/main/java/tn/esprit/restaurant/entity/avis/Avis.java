package tn.esprit.restaurant.entity.avis;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import tn.esprit.restaurant.entity.restaurant.Restaurant;

@Entity
@Table(name = "avis",
        uniqueConstraints = @UniqueConstraint(columnNames = {"restaurant_id", "client_id"}))
public class Avis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;

    // id externe : User Service
    @Column(nullable = false)
    private Long clientId;

    private int note;

    @Column(length = 1000)
    private String commentaire;

    @Column(name = "date_avis", nullable = false)
    private LocalDateTime date;

    public Avis() {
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

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public int getNote() {
        return note;
    }

    public void setNote(int note) {
        this.note = note;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }
}