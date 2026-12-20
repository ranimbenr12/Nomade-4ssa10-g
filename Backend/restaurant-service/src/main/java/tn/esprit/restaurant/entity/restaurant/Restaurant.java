package tn.esprit.restaurant.entity.restaurant;

import java.util.UUID;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;

@Entity
@Table(name = "restaurants",
        uniqueConstraints = @UniqueConstraint(columnNames = {"hotel_id", "nom"}))
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Hôtel où se trouve le restaurant (id externe : Booking Service)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(nullable = false, length = 36)
    private UUID hotelId;

    @Column(nullable = false, length = 100)
    private String hotelNom;

    // Partenaire propriétaire (id externe : User Service)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(nullable = false, length = 36)
    private UUID prestataireId;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 60)
    private String typeCuisine;

    // Coin séparé dans l'hôtel (ex. Terrasse 5e étage)
    @Column(nullable = false, length = 150)
    private String emplacement;

    // Tarif hors séjour
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prixMoyenParPersonne;

    // Réduction accordée aux résidents de l'hôtel
    private int reductionResidentPourcent;

    @Column(length = 100)
    private String horaires;

    private boolean livraisonChambreActive;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RestaurantStatus statut = RestaurantStatus.ACTIF;

    public Restaurant() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getHotelId() {
        return hotelId;
    }

    public void setHotelId(UUID hotelId) {
        this.hotelId = hotelId;
    }

    public String getHotelNom() {
        return hotelNom;
    }

    public void setHotelNom(String hotelNom) {
        this.hotelNom = hotelNom;
    }

    public UUID getPrestataireId() {
        return prestataireId;
    }

    public void setPrestataireId(UUID prestataireId) {
        this.prestataireId = prestataireId;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getTypeCuisine() {
        return typeCuisine;
    }

    public void setTypeCuisine(String typeCuisine) {
        this.typeCuisine = typeCuisine;
    }

    public String getEmplacement() {
        return emplacement;
    }

    public void setEmplacement(String emplacement) {
        this.emplacement = emplacement;
    }

    public BigDecimal getPrixMoyenParPersonne() {
        return prixMoyenParPersonne;
    }

    public void setPrixMoyenParPersonne(BigDecimal prixMoyenParPersonne) {
        this.prixMoyenParPersonne = prixMoyenParPersonne;
    }

    public int getReductionResidentPourcent() {
        return reductionResidentPourcent;
    }

    public void setReductionResidentPourcent(int reductionResidentPourcent) {
        this.reductionResidentPourcent = reductionResidentPourcent;
    }

    public String getHoraires() {
        return horaires;
    }

    public void setHoraires(String horaires) {
        this.horaires = horaires;
    }

    public boolean isLivraisonChambreActive() {
        return livraisonChambreActive;
    }

    public void setLivraisonChambreActive(boolean livraisonChambreActive) {
        this.livraisonChambreActive = livraisonChambreActive;
    }

    public RestaurantStatus getStatut() {
        return statut;
    }

    public void setStatut(RestaurantStatus statut) {
        this.statut = statut;
    }
}