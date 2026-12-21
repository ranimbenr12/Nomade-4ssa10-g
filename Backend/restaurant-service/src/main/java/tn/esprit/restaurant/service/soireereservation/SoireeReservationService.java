package tn.esprit.restaurant.service.soireereservation;

import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.restaurant.common.exception.BadRequestException;
import tn.esprit.restaurant.common.exception.ConflictException;
import tn.esprit.restaurant.common.exception.ResourceNotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import tn.esprit.restaurant.dto.soireereservation.SoireeReservationRequest;
import tn.esprit.restaurant.dto.soireereservation.SoireeReservationResponse;
import tn.esprit.restaurant.entity.reservation.TypeClient;
import tn.esprit.restaurant.entity.restaurant.Restaurant;
import tn.esprit.restaurant.entity.restaurant.RestaurantStatus;
import tn.esprit.restaurant.entity.soiree.SoireeTheme;
import tn.esprit.restaurant.entity.soireereservation.SoireeReservation;
import tn.esprit.restaurant.entity.soireereservation.SoireeReservationStatus;
import tn.esprit.restaurant.mapper.soireereservation.SoireeReservationMapper;
import tn.esprit.restaurant.repository.soireereservation.SoireeReservationRepository;
import tn.esprit.restaurant.service.soiree.SoireeThemeService;

@Service
@Transactional(readOnly = true)
public class SoireeReservationService {

    private final SoireeReservationRepository reservationRepository;
    private final SoireeThemeService soireeService;

    public SoireeReservationService(SoireeReservationRepository reservationRepository,
                                    SoireeThemeService soireeService) {
        this.reservationRepository = reservationRepository;
        this.soireeService = soireeService;
    }

    /** Liste les réservations, avec filtres optionnels soireeId et clientId */
    public List<SoireeReservationResponse> findAll(Long soireeId, UUID clientId) {
        List<SoireeReservation> reservations;
        if (soireeId != null && clientId != null) {
            reservations = reservationRepository.findBySoireeIdAndClientId(soireeId, clientId);
        } else if (soireeId != null) {
            reservations = reservationRepository.findBySoireeId(soireeId);
        } else if (clientId != null) {
            reservations = reservationRepository.findByClientId(clientId);
        } else {
            reservations = reservationRepository.findAll();
        }
        return reservations.stream().map(SoireeReservationMapper::toResponse).toList();
    }

    public SoireeReservationResponse findById(Long id) {
        return SoireeReservationMapper.toResponse(getReservation(id));
    }

    @Transactional
    public SoireeReservationResponse create(SoireeReservationRequest request) {
        SoireeTheme soiree = soireeService.getSoiree(request.soireeId());
        verifierSoireeReservable(soiree);
        verifierSejour(request);
        soireeService.reserverPlaces(soiree, request.nbPlaces()); // 409 si plus assez de places

        SoireeReservation reservation = new SoireeReservation();
        SoireeReservationMapper.updateEntity(reservation, request, soiree, calculerMontant(soiree, request));
        reservation.setDateReservation(LocalDateTime.now());
        reservation.setStatut(SoireeReservationStatus.CONFIRMEE);
        return SoireeReservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public SoireeReservationResponse update(Long id, SoireeReservationRequest request) {
        SoireeReservation reservation = getReservation(id);
        if (reservation.getStatut() == SoireeReservationStatus.ANNULEE) {
            throw new ConflictException("Une réservation annulée ne peut plus être modifiée");
        }
        SoireeTheme soiree = reservation.getSoiree();
        if (!soiree.getId().equals(request.soireeId())) {
            throw new BadRequestException("On ne peut pas changer de soirée : annulez puis créez une nouvelle réservation");
        }
        verifierSoireeReservable(soiree);
        verifierSejour(request);

        // on ne bouge que la différence de places
        int difference = request.nbPlaces() - reservation.getNbPlaces();
        if (difference > 0) {
            soireeService.reserverPlaces(soiree, difference);
        } else if (difference < 0) {
            soireeService.libererPlaces(soiree, -difference);
        }
        SoireeReservationMapper.updateEntity(reservation, request, soiree, calculerMontant(soiree, request));
        return SoireeReservationMapper.toResponse(reservationRepository.save(reservation));
    }

    /** Annule la réservation et rend les places */
    @Transactional
    public SoireeReservationResponse annuler(Long id) {
        SoireeReservation reservation = getReservation(id);
        if (reservation.getStatut() == SoireeReservationStatus.ANNULEE) {
            throw new ConflictException("Cette réservation est déjà annulée");
        }
        if (reservation.getSoiree().getDateHeure().isBefore(LocalDateTime.now())) {
            throw new ConflictException("La soirée est déjà passée : annulation impossible");
        }
        soireeService.libererPlaces(reservation.getSoiree(), reservation.getNbPlaces());
        reservation.setStatut(SoireeReservationStatus.ANNULEE);
        return SoireeReservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public void delete(Long id) {
        SoireeReservation reservation = getReservation(id);
        SoireeTheme soiree = reservation.getSoiree();
        if (soiree.getDateHeure().isBefore(LocalDateTime.now())) {
            throw new ConflictException("La soirée est déjà passée : la réservation est conservée dans l'historique");
        }
        if (reservation.getStatut() == SoireeReservationStatus.CONFIRMEE) {
            soireeService.libererPlaces(soiree, reservation.getNbPlaces());
        }
        reservationRepository.delete(reservation);
    }

    /** Réaction à ReservationCancelled (Booking) : annule les réservations de soirée à venir et rend les places. Idempotent. */
    @Transactional
    public int annulerParSejour(UUID sejourId) {
        int annulees = 0;
        for (SoireeReservation r : reservationRepository.findBySejourIdAndStatut(sejourId, SoireeReservationStatus.CONFIRMEE)) {
            if (r.getSoiree().getDateHeure().isAfter(LocalDateTime.now())) {
                soireeService.libererPlaces(r.getSoiree(), r.getNbPlaces());
                r.setStatut(SoireeReservationStatus.ANNULEE);
                annulees++;
            }
        }
        return annulees;
    }

    public SoireeReservation getReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation de soirée", id));
    }

    private void verifierSoireeReservable(SoireeTheme soiree) {
        if (soiree.getDateHeure().isBefore(LocalDateTime.now())) {
            throw new ConflictException("La soirée \"" + soiree.getTitre() + "\" est déjà passée");
        }
        Restaurant restaurant = soiree.getRestaurant();
        if (restaurant.getStatut() != RestaurantStatus.ACTIF) {
            throw new ConflictException("Le restaurant \"" + restaurant.getNom() + "\" est fermé");
        }
    }

    private void verifierSejour(SoireeReservationRequest request) {
        if (request.typeClient() == TypeClient.RESIDENT && request.sejourId() == null) {
            throw new BadRequestException("sejourId est obligatoire pour un client résident");
        }
    }

    /** prix par personne x places, avec la réduction du restaurant pour un résident */
    private BigDecimal calculerMontant(SoireeTheme soiree, SoireeReservationRequest request) {
        BigDecimal montant = soiree.getPrixParPersonne().multiply(BigDecimal.valueOf(request.nbPlaces()));
        if (request.typeClient() == TypeClient.RESIDENT) {
            BigDecimal taux = BigDecimal.valueOf(100 - soiree.getRestaurant().getReductionResidentPourcent())
                    .divide(BigDecimal.valueOf(100));
            montant = montant.multiply(taux);
        }
        return montant.setScale(2, RoundingMode.HALF_UP);
    }
}