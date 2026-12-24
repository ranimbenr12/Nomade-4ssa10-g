package tn.esprit.hotel.booking.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.hotel.booking.dto.ReservationRequest;
import tn.esprit.hotel.booking.dto.ReservationResponse;
import tn.esprit.hotel.booking.entity.Chambre;
import tn.esprit.hotel.booking.entity.Disponibilite;
import tn.esprit.hotel.booking.entity.Reservation;
import tn.esprit.hotel.booking.enums.StatutReservation;
import tn.esprit.hotel.booking.exception.ConflictException;
import tn.esprit.hotel.booking.exception.ResourceNotFoundException;
import tn.esprit.hotel.booking.repository.ChambreRepository;
import tn.esprit.hotel.booking.repository.DisponibiliteRepository;
import tn.esprit.hotel.booking.repository.ReservationRepository;
import feign.FeignException;
import org.springframework.beans.factory.annotation.Value;
import tn.esprit.hotel.booking.dto.PaiementDto;
import tn.esprit.hotel.booking.dto.ReservationDetailsResponse;
import tn.esprit.hotel.booking.dto.SejourActifResponse;
import tn.esprit.hotel.booking.dto.StayInfoResponse;
import tn.esprit.hotel.booking.dto.UserDto;
import tn.esprit.hotel.booking.entity.Hotel;
import tn.esprit.hotel.booking.feignClient.PaymentClient;
import tn.esprit.hotel.booking.feignClient.UserClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import tn.esprit.hotel.booking.producer.ReservationProducer;

@Service
@RequiredArgsConstructor
@Transactional
public class ReservationService {
    private final ReservationProducer reservationProducer;

    private static final List<StatutReservation> STATUTS_ACTIFS = List.of(
            StatutReservation.EN_ATTENTE, StatutReservation.CONFIRMEE, StatutReservation.EN_COURS);

    private final ReservationRepository reservationRepository;
    private final ChambreRepository chambreRepository;
    private final DisponibiliteRepository disponibiliteRepository;
    private final PaymentClient paymentClient;
    private final UserClient userClient;

    @Value("${nomade.user-check.enabled:false}")
    private boolean userCheckEnabled;

    // statuts qui comptent comme un vrai séjour pour Activity et Restaurant
    private static final List<StatutReservation> STATUTS_SEJOUR = List.of(
            StatutReservation.CONFIRMEE, StatutReservation.EN_COURS);

    public ReservationResponse creer(ReservationRequest request) {
        verifierClientExiste(request.clientId());
        Chambre chambre = chambreRepository.findById(request.chambreId())
                .orElseThrow(() -> new ResourceNotFoundException("Chambre introuvable : " + request.chambreId()));

        verifierDates(request.dateDebut(), request.dateFin());
        verifierCapacite(chambre, request.nbPersonnes());
        verifierPeriodeLibre(chambre, request.dateDebut(), request.dateFin(), null);

        Reservation reservation = new Reservation();
        reservation.setClientId(request.clientId());
        reservation.setPaymentId(request.paymentId());
        reservation.setChambre(chambre);
        reservation.setHotelId(chambre.getHotel().getId());
        reservation.setDateDebut(request.dateDebut());
        reservation.setDateFin(request.dateFin());
        reservation.setNbPersonnes(request.nbPersonnes());
        reservation.setMontantTotal(calculerMontant(chambre, request.dateDebut(), request.dateFin()));
        reservation.setStatut(StatutReservation.EN_ATTENTE);
        Reservation saved = reservationRepository.save(reservation);

        // la réservation bloque la période dans le planning de la chambre
        Disponibilite blocage = new Disponibilite();
        blocage.setChambre(chambre);
        blocage.setReservation(saved);
        blocage.setDateDebut(request.dateDebut());
        blocage.setDateFin(request.dateFin());
        blocage.setDisponible(false);
        disponibiliteRepository.save(blocage);


        // Publication asynchrone dans RabbitMQ
        String message = "Nouvelle réservation : " + saved.getId()
                + " | chambre " + chambre.getNumero()
                + " | du " + saved.getDateDebut() + " au " + saved.getDateFin()
                + " | montant " + saved.getMontantTotal();
        reservationProducer.envoyerNotification(message);

        return ReservationResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> lister(UUID clientId, UUID chambreId) {
        List<Reservation> reservations;
        if (clientId != null) {
            reservations = reservationRepository.findByClientId(clientId);
        } else if (chambreId != null) {
            reservations = reservationRepository.findByChambreId(chambreId);
        } else {
            reservations = reservationRepository.findAll();
        }
        return reservations.stream().map(ReservationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ReservationResponse trouver(UUID id) {
        return ReservationResponse.from(chercher(id));
    }

    // la chambre et le client d'une réservation ne changent pas : seuls dates, personnes et paiement sont modifiables
    public ReservationResponse modifier(UUID id, ReservationRequest request) {
        Reservation reservation = chercher(id);
        if (reservation.getStatut() != StatutReservation.EN_ATTENTE) {
            throw new ConflictException("Seule une réservation EN_ATTENTE peut être modifiée");
        }
        Chambre chambre = reservation.getChambre();
        verifierDates(request.dateDebut(), request.dateFin());
        verifierCapacite(chambre, request.nbPersonnes());
        verifierPeriodeLibre(chambre, request.dateDebut(), request.dateFin(), id);

        reservation.setDateDebut(request.dateDebut());
        reservation.setDateFin(request.dateFin());
        reservation.setNbPersonnes(request.nbPersonnes());
        reservation.setPaymentId(request.paymentId());
        reservation.setMontantTotal(calculerMontant(chambre, request.dateDebut(), request.dateFin()));

        disponibiliteRepository.findByReservationId(id).forEach(d -> {
            d.setDateDebut(request.dateDebut());
            d.setDateFin(request.dateFin());
        });
        return ReservationResponse.from(reservation);
    }

    public ReservationResponse confirmer(UUID id) {
        Reservation reservation = chercher(id);
        exigerStatut(reservation, "confirmée", StatutReservation.EN_ATTENTE);
        reservation.confirmer();
        return ReservationResponse.from(reservation);
    }

    public ReservationResponse annuler(UUID id) {
        Reservation reservation = chercher(id);
        exigerStatut(reservation, "annulée", StatutReservation.EN_ATTENTE, StatutReservation.CONFIRMEE);
        reservation.annuler();
        disponibiliteRepository.deleteByReservationId(id); // la période est libérée
        reservationProducer.envoyerNotification("Réservation annulée : " + id);
        return ReservationResponse.from(reservation);
    }

    public ReservationResponse demarrer(UUID id) {
        Reservation reservation = chercher(id);
        exigerStatut(reservation, "démarrée", StatutReservation.CONFIRMEE);
        reservation.setStatut(StatutReservation.EN_COURS);
        return ReservationResponse.from(reservation);
    }

    public ReservationResponse terminer(UUID id) {
        Reservation reservation = chercher(id);
        exigerStatut(reservation, "terminée", StatutReservation.EN_COURS);
        reservation.setStatut(StatutReservation.TERMINEE);
        return ReservationResponse.from(reservation);
    }

    public void supprimer(UUID id) {
        Reservation reservation = chercher(id);
        disponibiliteRepository.deleteByReservationId(id);
        reservationRepository.delete(reservation);
    }

    private Reservation chercher(UUID id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable : " + id));
    }

    private void exigerStatut(Reservation reservation, String action, StatutReservation... autorises) {
        for (StatutReservation statut : autorises) {
            if (reservation.getStatut() == statut) {
                return;
            }
        }
        throw new ConflictException("La réservation ne peut pas être " + action
                + " (statut actuel : " + reservation.getStatut() + ")");
    }

    private void verifierDates(LocalDate debut, LocalDate fin) {
        if (!fin.isAfter(debut)) {
            throw new IllegalArgumentException("dateFin doit être après dateDebut");
        }
        if (debut.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("dateDebut ne peut pas être dans le passé");
        }
    }

    private void verifierCapacite(Chambre chambre, int nbPersonnes) {
        if (nbPersonnes > chambre.getCapacite()) {
            throw new IllegalArgumentException(
                    "La chambre accepte au maximum " + chambre.getCapacite() + " personne(s)");
        }
    }

    private void verifierPeriodeLibre(Chambre chambre, LocalDate debut, LocalDate fin, UUID reservationExclue) {
        if (!chambre.isActive()) {
            throw new ConflictException("La chambre est désactivée");
        }
        boolean reserveeParUneAutre = (reservationExclue == null)
                ? reservationRepository.existeChevauchement(chambre.getId(), debut, fin, STATUTS_ACTIFS)
                : reservationRepository.existeChevauchementHors(
                chambre.getId(), debut, fin, STATUTS_ACTIFS, reservationExclue);
        boolean bloqueeManuellement = disponibiliteRepository
                .existsByChambreIdAndDisponibleFalseAndReservationIsNullAndDateDebutLessThanAndDateFinGreaterThan(
                        chambre.getId(), fin, debut);
        if (reserveeParUneAutre || bloqueeManuellement) {
            throw new ConflictException("La chambre n'est pas disponible sur cette période");
        }
    }

    private BigDecimal calculerMontant(Chambre chambre, LocalDate debut, LocalDate fin) {
        long nuits = ChronoUnit.DAYS.between(debut, fin);
        return chambre.getPrixParNuit().multiply(BigDecimal.valueOf(nuits));
    }
    public void confirmerApresPaiement(UUID reservationId) {
        Reservation reservation = chercher(reservationId);
        if (reservation.getStatut() == StatutReservation.EN_ATTENTE) {
            reservation.confirmer();
            reservationProducer.envoyerNotification("Réservation confirmée : " + reservationId);
        }
    }
    // ================= COMMUNICATION SYNCHRONE =================

    // Booking → User : le client doit exister
    private void verifierClientExiste(UUID clientId) {
        if (!userCheckEnabled) {
            System.out.println("Vérification du client désactivée (User Service pas encore disponible)");
            return;
        }
        try {
            UserDto user = userClient.findById(clientId);
            System.out.println("Client vérifié dans User Service : " + user.email());
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Client introuvable : " + clientId);
        }
        // User arrêté → l'exception remonte au GlobalExceptionHandler → 503
    }

    // Booking → Payment (+ User) : réservation enrichie, comme la candidature enrichie de l'atelier
    @Transactional(readOnly = true)
    public ReservationDetailsResponse details(UUID id) {
        Reservation reservation = chercher(id);
        List<PaiementDto> paiements = paymentClient.findByReservation(id);        // appel Feign 1
        UserDto client = userCheckEnabled ? userClient.findById(reservation.getClientId()) : null; // appel Feign 2
        return new ReservationDetailsResponse(ReservationResponse.from(reservation), paiements, client);
    }

    // Activity / Restaurant → Booking : le client a-t-il un séjour confirmé ou en cours dans cet hôtel ?
    @Transactional(readOnly = true)
    public SejourActifResponse sejourActif(UUID clientId, UUID hotelId) {
        return reservationRepository
                .findFirstByClientIdAndHotelIdAndStatutInAndDateFinGreaterThanEqualOrderByDateDebutAsc(
                        clientId, hotelId, STATUTS_SEJOUR, LocalDate.now())
                .map(SejourActifResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucun séjour actif pour le client " + clientId + " dans l'hôtel " + hotelId));
    }

    // Transport → Booking : adresse de l'hôtel et dates du séjour
    @Transactional(readOnly = true)
    public StayInfoResponse stayInfo(UUID reservationId) {
        Reservation r = chercher(reservationId);
        Hotel hotel = r.getChambre().getHotel();
        return new StayInfoResponse(r.getId(), r.getClientId(), hotel.getId(), hotel.getNom(),
                hotel.getAdresse(), hotel.getVille(), r.getDateDebut(), r.getDateFin(), r.getNbPersonnes());
    }
}