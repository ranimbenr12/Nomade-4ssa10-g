package tn.esprit.restaurant.entity.roomservice;

import jakarta.persistence.*;
import java.math.BigDecimal;
import tn.esprit.restaurant.entity.plat.Plat;

@Entity
@Table(name = "order_lines")
public class OrderLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "commande_id")
    private RoomServiceOrder commande;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plat_id")
    private Plat plat;

    private int quantite;

    // Prix du plat au moment de la commande (figé)
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prixUnitaire;

    public OrderLine() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public RoomServiceOrder getCommande() {
        return commande;
    }

    public void setCommande(RoomServiceOrder commande) {
        this.commande = commande;
    }

    public Plat getPlat() {
        return plat;
    }

    public void setPlat(Plat plat) {
        this.plat = plat;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public BigDecimal getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(BigDecimal prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }
}