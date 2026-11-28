package com.nomade.transport.repository;

import com.nomade.transport.entity.Vehicule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {

    boolean existsByImmatriculation(String immatriculation);

    /**
     * Véhicules de la ville, marqués disponibles, sans location active (EN_ATTENTE / CONFIRMEE)
     * qui chevauche la période [debut, fin].
     */
    @Query("""
            SELECT v FROM Vehicule v
            WHERE v.disponible = true
              AND LOWER(v.ville) = LOWER(:ville)
              AND NOT EXISTS (
                  SELECT l FROM LocationVoiture l
                  WHERE l.vehicule = v
                    AND l.statut IN (com.nomade.transport.enums.StatutReservation.EN_ATTENTE,
                                     com.nomade.transport.enums.StatutReservation.CONFIRMEE)
                    AND l.dateDebut < :fin AND l.dateFin > :debut)
            """)
    List<Vehicule> findDisponibles(@Param("ville") String ville,
                                   @Param("debut") LocalDate debut,
                                   @Param("fin") LocalDate fin);
}
