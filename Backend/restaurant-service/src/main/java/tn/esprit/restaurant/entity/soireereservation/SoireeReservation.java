package tn.esprit.restaurant.entity.soireereservation;

import java.util.UUID;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import tn.esprit.restaurant.entity.reservation.TypeClient;
import tn.esprit.restaurant.entity.soiree.SoireeTheme;

@Entity
@Table(name = "soiree_reservations")
public class SoireeReservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "soiree_id")
    private SoireeTheme soiree;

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

    private int nbPlaces;

    // calculé par le service (réduction résident incluse)
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montant;

    // date à laquelle le client a réservé
    @Column(nullable = false)
    private LocalDateTime dateReservation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SoireeReservationStatus statut = SoireeReservationStatus.CONFIRMEE;

    public SoireeReservation() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public SoireeTheme getSoiree() {
        return soiree;
    }

    public void setSoiree(SoireeTheme soiree) {
        this.soiree = soiree;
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

    public int getNbPlaces() {
        return nbPlaces;
    }

    public void setNbPlaces(int nbPlaces) {
        this.nbPlaces = nbPlaces;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public LocalDateTime getDateReservation() {
        return dateReservation;
    }

    public void setDateReservation(LocalDateTime dateReservation) {
        this.dateReservation = dateReservation;
    }

    public SoireeReservationStatus getStatut() {
        return statut;
    }

    public void setStatut(SoireeReservationStatus statut) {
        this.statut = statut;
    }
}