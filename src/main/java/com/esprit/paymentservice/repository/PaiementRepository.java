package com.esprit.paymentservice.repository;

import com.esprit.paymentservice.entity.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    List<Paiement> findByClientId(Long clientId);
}