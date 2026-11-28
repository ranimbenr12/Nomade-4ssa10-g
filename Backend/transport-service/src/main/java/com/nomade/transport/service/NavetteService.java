package com.nomade.transport.service;

import com.nomade.transport.dto.TransportDtos.NavetteDisponible;
import com.nomade.transport.dto.TransportDtos.NavetteRequest;
import com.nomade.transport.dto.TransportDtos.ReservationNavetteRequest;
import com.nomade.transport.dto.TransportDtos.StatutRequest;
import com.nomade.transport.entity.Navette;
import com.nomade.transport.entity.ReservationNavette;
import com.nomade.transport.enums.Aeroport;
import com.nomade.transport.enums.Direction;
import com.nomade.transport.exception.ConflictException;
import com.nomade.transport.exception.ResourceNotFoundException;
import com.nomade.transport.repository.NavetteRepository;
import com.nomade.transport.repository.ReservationNavetteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NavetteService {

    private final NavetteRepository navetteRepository;
    private final ReservationNavetteRepository reservationRepository;

    public NavetteService(NavetteRepository navetteRepository,
                          ReservationNavetteRepository reservationRepository) {
        this.navetteRepository = navetteRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public Navette ajouterNavette(NavetteRequest req) {
        Navette n = new Navette();
        n.setPartenaireId(req.partenaireId());
        n.setHotelId(req.hotelId());
        n.setAeroport(req.aeroport());
        n.setDirection(req.direction());
        n.setCapacite(req.capacite());
        n.setPrixParPersonne(req.prixParPersonne());
        n.setActive(true);
        return navetteRepository.save(n);
    }

    /** Si dateHeure est fourni, on calcule les places restantes pour ce départ. */
    @Transactional(readOnly = true)
    public List<NavetteDisponible> chercher(Aeroport aeroport, Direction direction, LocalDateTime dateHeure) {
        return navetteRepository.findByAeroportAndDirectionAndActiveTrue(aeroport, direction).stream()
                .map(n -> new NavetteDisponible(n.getId(), n.getHotelId(), n.getAeroport(), n.getDirection(),
                        n.getCapacite(), n.getPrixParPersonne(),
                        dateHeure == null ? null : placesRestantes(n, dateHeure)))
                .toList();
    }

    /** Navette.placesRestantes(dateHeure) du diagramme de classes. */
    @Transactional(readOnly = true)
    public int placesRestantes(Navette n, LocalDateTime dateHeure) {
        return n.placesRestantes((int) reservationRepository.countPassagers(n.getId(), dateHeure));
    }

    @Transactional
    public ReservationNavette reserver(Long navetteId, ReservationNavetteRequest req) {
        Navette n = navetteRepository.findById(navetteId)
                .orElseThrow(() -> new ResourceNotFoundException("Navette introuvable : " + navetteId));
        if (!n.isActive()) {
            throw new IllegalArgumentException("Cette navette n'est plus active");
        }
        int restantes = placesRestantes(n, req.dateHeure());
        if (req.nombrePassagers() > restantes) {
            throw new ConflictException("Navette complète : " + restantes + " place(s) restante(s)");
        }
        ReservationNavette r = new ReservationNavette();
        r.setClientId(req.clientId());
        r.setNavette(n);
        r.setDateHeure(req.dateHeure());
        r.setNumeroVol(req.numeroVol());
        r.setNombrePassagers(req.nombrePassagers());
        return reservationRepository.save(r);
    }

    @Transactional
    public ReservationNavette changerStatut(Long id, StatutRequest req) {
        ReservationNavette r = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation navette introuvable : " + id));
        LocationVoitureService.appliquerStatut(r, req.statut());
        return reservationRepository.save(r);
    }
}
