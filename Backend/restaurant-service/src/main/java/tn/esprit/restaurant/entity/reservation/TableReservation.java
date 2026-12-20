package tn.esprit.restaurant.entity.reservation;

import java.util.UUID;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import tn.esprit.restaurant.entity.restaurant.Restaurant;
import tn.esprit.restaurant.entity.table.RestaurantTable;

@Entity
@Table(name = "table_reservations")
public class TableReservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;

    // Table attribuée (facultative)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_table_id")
    private RestaurantTable restaurantTable;

    // id externe : User Service
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(nullable = false, length = 36)
    private UUID clientId;

    // id externe : Booking Service (obligatoire pour un résident)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(length = 36)
    private UUID sejourId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeClient typeClient;

    @Column(name = "date_reservation", nullable = false)
    private LocalDate date;

    @Column(name = "heure_reservation", nullable = false)
    private LocalTime heure;

    private int nbPersonnes;

    @Column(precision = 10, scale = 2)
    private BigDecimal montantEstime;

    @Column(length = 300)
    private String demandeSpeciale;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TableReservationStatus statut = TableReservationStatus.CONFIRMEE;

    public TableReservation() {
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

    public RestaurantTable getRestaurantTable() {
        return restaurantTable;
    }

    public void setRestaurantTable(RestaurantTable restaurantTable) {
        this.restaurantTable = restaurantTable;
    }

    public UUID getClientId() {
        return clientId;
    }

    public void setClientId(UUID clientId) {
        this.clientId = clientId;
    }

    public UUID getSejourId() {
        return sejourId;
    }

    public void setSejourId(UUID sejourId) {
        this.sejourId = sejourId;
    }

    public TypeClient getTypeClient() {
        return typeClient;
    }

    public void setTypeClient(TypeClient typeClient) {
        this.typeClient = typeClient;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getHeure() {
        return heure;
    }

    public void setHeure(LocalTime heure) {
        this.heure = heure;
    }

    public int getNbPersonnes() {
        return nbPersonnes;
    }

    public void setNbPersonnes(int nbPersonnes) {
        this.nbPersonnes = nbPersonnes;
    }

    public BigDecimal getMontantEstime() {
        return montantEstime;
    }

    public void setMontantEstime(BigDecimal montantEstime) {
        this.montantEstime = montantEstime;
    }

    public String getDemandeSpeciale() {
        return demandeSpeciale;
    }

    public void setDemandeSpeciale(String demandeSpeciale) {
        this.demandeSpeciale = demandeSpeciale;
    }

    public TableReservationStatus getStatut() {
        return statut;
    }

    public void setStatut(TableReservationStatus statut) {
        this.statut = statut;
    }
}