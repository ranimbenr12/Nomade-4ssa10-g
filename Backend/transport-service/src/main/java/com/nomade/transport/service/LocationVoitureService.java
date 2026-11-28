package com.nomade.transport.service;

import com.nomade.transport.dto.TransportDtos.LocationRequest;
import com.nomade.transport.dto.TransportDtos.StatutRequest;
import com.nomade.transport.dto.TransportDtos.VehiculeRequest;
import com.nomade.transport.entity.LocationVoiture;
import com.nomade.transport.entity.Vehicule;
import com.nomade.transport.enums.StatutReservation;
import com.nomade.transport.exception.ConflictException;
import com.nomade.transport.exception.ResourceNotFoundException;
import com.nomade.transport.repository.LocationVoitureRepository;
import com.nomade.transport.repository.VehiculeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class LocationVoitureService {

    private final VehiculeRepository vehiculeRepository;
    private final LocationVoitureRepository locationRepository;

    public LocationVoitureService(VehiculeRepository vehiculeRepository,
                                  LocationVoitureRepository locationRepository) {
        this.vehiculeRepository = vehiculeRepository;
        this.locationRepository = locationRepository;
    }

    @Transactional
    public Vehicule ajouterVehicule(VehiculeRequest req) {
        if (vehiculeRepository.existsByImmatriculation(req.immatriculation())) {
            throw new ConflictException("Immatriculation déjà enregistrée : " + req.immatriculation());
        }
        Vehicule v = new Vehicule();
        v.setPartenaireId(req.partenaireId());
        v.setMarque(req.marque());
        v.setModele(req.modele());
        v.setImmatriculation(req.immatriculation());
        v.setCategorie(req.categorie());
        v.setNombrePlaces(req.nombrePlaces());
        v.setBoiteVitesse(req.boiteVitesse());
        v.setCarburant(req.carburant());
        v.setPrixParJour(req.prixParJour());
        v.setVille(req.ville());
        v.setDisponible(true);
        return vehiculeRepository.save(v);
    }

    @Transactional(readOnly = true)
    public List<Vehicule> chercherDisponibles(String ville, LocalDate debut, LocalDate fin) {
        verifierPeriode(debut, fin);
        return vehiculeRepository.findDisponibles(ville, debut, fin);
    }

    /** Vehicule.estDisponible(debut, fin) du diagramme de classes. */
    @Transactional(readOnly = true)
    public boolean estDisponible(Vehicule v, LocalDate debut, LocalDate fin) {
        return v.isDisponible() && !locationRepository.existsChevauchement(v.getId(), debut, fin);
    }

    @Transactional
    public LocationVoiture louer(LocationRequest req) {
        verifierPeriode(req.dateDebut(), req.dateFin());
        Vehicule v = vehiculeRepository.findById(req.vehiculeId())
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable : " + req.vehiculeId()));
        if (!estDisponible(v, req.dateDebut(), req.dateFin())) {
            throw new ConflictException("Véhicule déjà loué sur ces dates");
        }
        LocationVoiture l = new LocationVoiture();
        l.setClientId(req.clientId());
        l.setVehicule(v);
        l.setReservationHotelId(req.reservationHotelId());
        l.setDateDebut(req.dateDebut());
        l.setDateFin(req.dateFin());
        l.setLieuPrise(req.lieuPrise());
        l.setLieuRetour(req.lieuRetour());
        return locationRepository.save(l); // montantTotal calculé dans @PrePersist
    }

    @Transactional
    public LocationVoiture changerStatut(Long id, StatutRequest req) {
        LocationVoiture l = locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location introuvable : " + id));
        appliquerStatut(l, req.statut());
        // TODO (Kafka) : publier TransportBooked vers Payment Service quand la location est confirmée
        return locationRepository.save(l);
    }

    static void appliquerStatut(com.nomade.transport.entity.ReservationTransport r,
                                com.nomade.transport.dto.TransportDtos.StatutCible statut) {
        switch (statut) {
            case CONFIRMEE -> r.confirmer();
            case ANNULEE -> r.annuler();
        }
    }

    private static void verifierPeriode(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null || !fin.isAfter(debut)) {
            throw new IllegalArgumentException("La date de fin doit être après la date de début");
        }
    }
}
