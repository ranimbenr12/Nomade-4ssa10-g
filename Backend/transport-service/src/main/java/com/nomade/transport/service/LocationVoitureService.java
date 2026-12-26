package com.nomade.transport.service;

import com.nomade.transport.client.BookingGateway;
import com.nomade.transport.client.StayInfo;
import com.nomade.transport.dto.TransportDtos.LocationRequest;
import com.nomade.transport.dto.TransportDtos.SuggestionTransport;
import com.nomade.transport.dto.TransportDtos.StatutRequest;
import com.nomade.transport.dto.TransportDtos.VehiculeRequest;
import com.nomade.transport.entity.LocationVoiture;
import com.nomade.transport.entity.Vehicule;
import com.nomade.transport.enums.StatutReservation;
import com.nomade.transport.exception.ConflictException;
import com.nomade.transport.exception.ResourceNotFoundException;
import com.nomade.transport.messaging.TransportProducer;
import com.nomade.transport.repository.LocationVoitureRepository;
import com.nomade.transport.repository.VehiculeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class LocationVoitureService {

    private final VehiculeRepository vehiculeRepository;
    private final LocationVoitureRepository locationRepository;
    private final BookingGateway bookingGateway;
    private final TransportProducer transportProducer;

    public LocationVoitureService(VehiculeRepository vehiculeRepository,
                                  LocationVoitureRepository locationRepository,
                                  BookingGateway bookingGateway,
                                  TransportProducer transportProducer) {
        this.vehiculeRepository = vehiculeRepository;
        this.locationRepository = locationRepository;
        this.bookingGateway = bookingGateway;
        this.transportProducer = transportProducer;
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

    /**
     * SYNCHRONE : lit le séjour dans Booking (OpenFeign) puis propose les véhicules libres
     * dans la ville de l'hôtel pendant tout le séjour.
     */
    @Transactional(readOnly = true)
    public SuggestionTransport suggestions(UUID reservationHotelId) {
        StayInfo sejour = bookingGateway.sejour(reservationHotelId);
        List<Vehicule> vehicules = (sejour.hotelVille() == null || sejour.dateDebut() == null
                || sejour.dateFin() == null || !sejour.dateFin().isAfter(sejour.dateDebut()))
                ? List.of()
                : vehiculeRepository.findDisponibles(sejour.hotelVille(), sejour.dateDebut(), sejour.dateFin());
        return new SuggestionTransport(sejour, vehicules);
    }

    @Transactional
    public LocationVoiture louer(LocationRequest req) {
        verifierPeriode(req.dateDebut(), req.dateFin());
        if (req.reservationHotelId() != null) {
            // SYNCHRONE : la location doit tomber pendant le séjour réservé dans Booking
            StayInfo sejour = bookingGateway.sejour(req.reservationHotelId());
            if (sejour.dateDebut() != null && sejour.dateFin() != null
                    && (req.dateDebut().isBefore(sejour.dateDebut()) || req.dateFin().isAfter(sejour.dateFin()))) {
                throw new IllegalArgumentException("La location doit être comprise dans le séjour à l'hôtel (du "
                        + sejour.dateDebut() + " au " + sejour.dateFin() + ")");
            }
        }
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
        LocationVoiture saved = locationRepository.save(l);
        // ASYNCHRONE : TransportBooked -> transportQueue (Payment pourra encaisser la location)
        transportProducer.envoyerNotification(switch (req.statut()) {
            case CONFIRMEE -> "Transport réservé : location " + saved.getId()
                    + " | client " + saved.getClientId()
                    + " | véhicule " + saved.getVehicule().getMarque() + " " + saved.getVehicule().getModele()
                    + " | du " + saved.getDateDebut() + " au " + saved.getDateFin()
                    + (saved.getReservationHotelId() != null ? " | réservation hôtel " + saved.getReservationHotelId() : "")
                    + " | montant " + saved.getMontantTotal();
            case ANNULEE -> "Transport annulé : location " + saved.getId();
        });
        return saved;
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
