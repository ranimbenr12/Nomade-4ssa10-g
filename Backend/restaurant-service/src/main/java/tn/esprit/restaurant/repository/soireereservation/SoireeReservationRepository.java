package tn.esprit.restaurant.repository.soireereservation;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import tn.esprit.restaurant.entity.soireereservation.SoireeReservation;
import tn.esprit.restaurant.entity.soireereservation.SoireeReservationStatus;

@Repository
public interface SoireeReservationRepository extends JpaRepository<SoireeReservation, Long> {

    List<SoireeReservation> findBySoireeId(Long soireeId);

    List<SoireeReservation> findByClientId(UUID clientId);

    List<SoireeReservation> findBySoireeIdAndClientId(Long soireeId, UUID clientId);

    List<SoireeReservation> findBySejourIdAndStatut(UUID sejourId, SoireeReservationStatus statut);
}