package tn.esprit.hotel.payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.hotel.payment.entity.Paiement;

import java.util.List;
import java.util.UUID;

public interface PaiementRepository extends JpaRepository<Paiement, UUID> {

    List<Paiement> findByReservationId(UUID reservationId);

    boolean existsByReservationId(UUID reservationId);
}
