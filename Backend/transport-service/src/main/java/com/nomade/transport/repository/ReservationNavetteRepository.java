package com.nomade.transport.repository;

import com.nomade.transport.entity.ReservationNavette;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface ReservationNavetteRepository extends JpaRepository<ReservationNavette, Long> {

    /** Nombre de passagers déjà réservés (hors annulations) sur un départ donné. */
    @Query("""
            SELECT COALESCE(SUM(r.nombrePassagers), 0) FROM ReservationNavette r
            WHERE r.navette.id = :navetteId
              AND r.dateHeure = :dateHeure
              AND r.statut <> com.nomade.transport.enums.StatutReservation.ANNULEE
            """)
    long countPassagers(@Param("navetteId") Long navetteId, @Param("dateHeure") LocalDateTime dateHeure);
}
