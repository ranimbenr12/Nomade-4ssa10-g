package tn.esprit.restaurant.service.reservation;

import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.restaurant.common.exception.BadRequestException;
import tn.esprit.restaurant.common.exception.ConflictException;
import tn.esprit.restaurant.common.exception.ResourceNotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import tn.esprit.restaurant.dto.reservation.TableReservationRequest;
import tn.esprit.restaurant.dto.reservation.TableReservationResponse;
import tn.esprit.restaurant.entity.reservation.TableReservation;
import tn.esprit.restaurant.entity.reservation.TableReservationStatus;
import tn.esprit.restaurant.entity.reservation.TypeClient;
import tn.esprit.restaurant.entity.restaurant.Restaurant;
import tn.esprit.restaurant.entity.restaurant.RestaurantStatus;
import tn.esprit.restaurant.entity.table.RestaurantTable;
import tn.esprit.restaurant.mapper.reservation.TableReservationMapper;
import tn.esprit.restaurant.repository.reservation.TableReservationRepository;
import tn.esprit.restaurant.service.restaurant.RestaurantService;
import tn.esprit.restaurant.service.table.RestaurantTableService;
import tn.esprit.restaurant.messaging.RestaurantEventPublisher;

@Service
@Transactional(readOnly = true)
public class TableReservationService {

    private final TableReservationRepository reservationRepository;
    private final RestaurantService restaurantService;
    private final RestaurantTableService tableService;
    private final RestaurantEventPublisher eventPublisher;

    public TableReservationService(TableReservationRepository reservationRepository,
                                   RestaurantService restaurantService,
                                   RestaurantTableService tableService,
                                   RestaurantEventPublisher eventPublisher) {
        this.reservationRepository = reservationRepository;
        this.restaurantService = restaurantService;
        this.tableService = tableService;
        this.eventPublisher = eventPublisher;
    }

    /** Liste les réservations, avec filtres optionnels restaurantId et clientId */
    public List<TableReservationResponse> findAll(Long restaurantId, UUID clientId) {
        List<TableReservation> reservations;
        if (restaurantId != null && clientId != null) {
            reservations = reservationRepository.findByRestaurantIdAndClientId(restaurantId, clientId);
        } else if (restaurantId != null) {
            reservations = reservationRepository.findByRestaurantId(restaurantId);
        } else if (clientId != null) {
            reservations = reservationRepository.findByClientId(clientId);
        } else {
            reservations = reservationRepository.findAll();
        }
        return reservations.stream().map(TableReservationMapper::toResponse).toList();
    }

    public TableReservationResponse findById(Long id) {
        return TableReservationMapper.toResponse(getReservation(id));
    }

    @Transactional
    public TableReservationResponse create(TableReservationRequest request) {
        if (request.date().isBefore(LocalDate.now())) {
            throw new BadRequestException("La date de réservation ne peut pas être dans le passé");
        }
        TableReservation reservation = new TableReservation();
        appliquer(reservation, request, null);
        TableReservation saved = reservationRepository.save(reservation);
        if (saved.getStatut() == TableReservationStatus.CONFIRMEE) {
            eventPublisher.publierTableReserved(saved); // envoyé après le commit
        }
        return TableReservationMapper.toResponse(saved);
    }

    @Transactional
    public TableReservationResponse update(Long id, TableReservationRequest request) {
        TableReservation reservation = getReservation(id);
        if (reservation.getStatut() == TableReservationStatus.TERMINEE) {
            throw new ConflictException("Une réservation terminée ne peut plus être modifiée");
        }
        appliquer(reservation, request, id);
        return TableReservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public void delete(Long id) {
        TableReservation reservation = getReservation(id);
        if (reservation.getStatut() == TableReservationStatus.TERMINEE) {
            throw new ConflictException("Une réservation terminée ne peut pas être supprimée");
        }
        reservationRepository.delete(reservation);
    }

    /** Réaction à ReservationCancelled (Booking) : annule les réservations de table à venir du séjour. Idempotent. */
    @Transactional
    public int annulerParSejour(UUID sejourId) {
        List<TableReservation> aAnnuler = reservationRepository
                .findBySejourIdAndStatut(sejourId, TableReservationStatus.CONFIRMEE).stream()
                .filter(r -> !r.getDate().isBefore(LocalDate.now()))
                .toList();
        aAnnuler.forEach(r -> r.setStatut(TableReservationStatus.ANNULEE));
        return aAnnuler.size();
    }

    public TableReservation getReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", id));
    }

    /** Règles métier communes à la création et à la modification */
    private void appliquer(TableReservation reservation, TableReservationRequest request, Long idCourant) {
        Restaurant restaurant = restaurantService.getRestaurant(request.restaurantId());
        if (restaurant.getStatut() != RestaurantStatus.ACTIF) {
            throw new ConflictException("Le restaurant \"" + restaurant.getNom() + "\" est fermé");
        }
        if (request.typeClient() == TypeClient.RESIDENT && request.sejourId() == null) {
            throw new BadRequestException("sejourId est obligatoire pour un client résident");
        }

        RestaurantTable table = null;
        if (request.tableId() != null) {
            table = tableService.getTable(request.tableId());
            if (!table.getRestaurant().getId().equals(restaurant.getId())) {
                throw new BadRequestException("La table " + table.getNumero() + " n'appartient pas à ce restaurant");
            }
            if (table.getCapacite() < request.nbPersonnes()) {
                throw new ConflictException("La table " + table.getNumero() + " a " + table.getCapacite()
                        + " places, " + request.nbPersonnes() + " demandées");
            }
            TableReservationStatus statut = request.statut() != null ? request.statut() : TableReservationStatus.CONFIRMEE;
            if (statut == TableReservationStatus.CONFIRMEE && tableDejaPrise(table.getId(), request, idCourant)) {
                throw new ConflictException("La table " + table.getNumero() + " est déjà réservée le "
                        + request.date() + " à " + request.heure());
            }
        }
        TableReservationMapper.updateEntity(reservation, request, restaurant, table, calculerMontant(restaurant, request));
    }

    private boolean tableDejaPrise(Long tableId, TableReservationRequest request, Long idCourant) {
        if (idCourant == null) {
            return reservationRepository.existsByRestaurantTableIdAndDateAndHeureAndStatut(
                    tableId, request.date(), request.heure(), TableReservationStatus.CONFIRMEE);
        }
        return reservationRepository.existsByRestaurantTableIdAndDateAndHeureAndStatutAndIdNot(
                tableId, request.date(), request.heure(), TableReservationStatus.CONFIRMEE, idCourant);
    }

    /** prix moyen x personnes, avec la réduction du restaurant pour un résident */
    private BigDecimal calculerMontant(Restaurant restaurant, TableReservationRequest request) {
        BigDecimal montant = restaurant.getPrixMoyenParPersonne()
                .multiply(BigDecimal.valueOf(request.nbPersonnes()));
        if (request.typeClient() == TypeClient.RESIDENT) {
            BigDecimal taux = BigDecimal.valueOf(100 - restaurant.getReductionResidentPourcent())
                    .divide(BigDecimal.valueOf(100));
            montant = montant.multiply(taux);
        }
        return montant.setScale(2, RoundingMode.HALF_UP);
    }
}