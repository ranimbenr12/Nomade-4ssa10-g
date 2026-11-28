package com.nomade.transport.repository;

import com.nomade.transport.entity.Navette;
import com.nomade.transport.enums.Aeroport;
import com.nomade.transport.enums.Direction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NavetteRepository extends JpaRepository<Navette, Long> {

    List<Navette> findByAeroportAndDirectionAndActiveTrue(Aeroport aeroport, Direction direction);
}
