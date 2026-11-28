package com.nomade.transport.repository;

import com.nomade.transport.entity.LocationVoiture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface LocationVoitureRepository extends JpaRepository<LocationVoiture, Long> {

    /** true si le véhicule est déjà loué (location active) sur une période qui chevauche [debut, fin]. */
    @Query("""
            SELECT CASE WHEN COUNT(l) > 0 THEN true ELSE false END FROM LocationVoiture l
            WHERE l.vehicule.id = :vehiculeId
              AND l.statut IN (com.nomade.transport.enums.StatutReservation.EN_ATTENTE,
                               com.nomade.transport.enums.StatutReservation.CONFIRMEE)
              AND l.dateDebut < :fin AND l.dateFin > :debut
            """)
    boolean existsChevauchement(@Param("vehiculeId") Long vehiculeId,
                                @Param("debut") LocalDate debut,
                                @Param("fin") LocalDate fin);
}
