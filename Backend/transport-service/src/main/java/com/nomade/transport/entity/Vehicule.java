package com.nomade.transport.entity;

import com.nomade.transport.enums.BoiteVitesse;
import com.nomade.transport.enums.Carburant;
import com.nomade.transport.enums.CategorieVehicule;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "vehicule")
public class Vehicule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Loueur partenaire (id externe -> User Service). */
    @Column(nullable = false)
    private Long partenaireId;

    private String marque;
    private String modele;

    @Column(nullable = false, unique = true)
    private String immatriculation;

    @Enumerated(EnumType.STRING)
    private CategorieVehicule categorie;

    private int nombrePlaces;

    @Enumerated(EnumType.STRING)
    private BoiteVitesse boiteVitesse;

    @Enumerated(EnumType.STRING)
    private Carburant carburant;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal prixParJour;

    private String ville;

    private boolean disponible = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPartenaireId() { return partenaireId; }
    public void setPartenaireId(Long partenaireId) { this.partenaireId = partenaireId; }
    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }
    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }
    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }
    public CategorieVehicule getCategorie() { return categorie; }
    public void setCategorie(CategorieVehicule categorie) { this.categorie = categorie; }
    public int getNombrePlaces() { return nombrePlaces; }
    public void setNombrePlaces(int nombrePlaces) { this.nombrePlaces = nombrePlaces; }
    public BoiteVitesse getBoiteVitesse() { return boiteVitesse; }
    public void setBoiteVitesse(BoiteVitesse boiteVitesse) { this.boiteVitesse = boiteVitesse; }
    public Carburant getCarburant() { return carburant; }
    public void setCarburant(Carburant carburant) { this.carburant = carburant; }
    public BigDecimal getPrixParJour() { return prixParJour; }
    public void setPrixParJour(BigDecimal prixParJour) { this.prixParJour = prixParJour; }
    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }
    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
}
