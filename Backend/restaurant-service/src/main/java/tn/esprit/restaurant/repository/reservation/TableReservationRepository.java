package tn.esprit.restaurant.repository.reservation;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import tn.esprit.restaurant.entity.reservation.TableReservation;
import tn.esprit.restaurant.entity.reservation.TableReservationStatus;

@Repository
public interface TableReservationRepository extends JpaRepository<TableReservation, Long> {

    List<TableReservation> findByRestaurantId(Long restaurantId);

    List<TableReservation> findByClientId(UUID clientId);

    List<TableReservation> findByRestaurantIdAndClientId(Long restaurantId, UUID clientId);

    boolean existsByRestaurantTableIdAndDateAndHeureAndStatut(Long tableId, LocalDate date, LocalTime heure,
                                                              TableReservationStatus statut);

    boolean existsByRestaurantTableIdAndDateAndHeureAndStatutAndIdNot(Long tableId, LocalDate date, LocalTime heure,
                                                                      TableReservationStatus statut, Long id);

    List<TableReservation> findBySejourIdAndStatut(UUID sejourId, TableReservationStatus statut);
}