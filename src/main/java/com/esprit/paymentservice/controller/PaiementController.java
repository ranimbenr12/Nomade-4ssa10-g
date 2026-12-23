package com.esprit.paymentservice.controller;

import com.esprit.paymentservice.dto.FactureResponse;
import com.esprit.paymentservice.dto.PaiementRequest;
import com.esprit.paymentservice.dto.PaiementResponse;
import com.esprit.paymentservice.dto.RemboursementRequest;
import com.esprit.paymentservice.service.PaiementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/paiements")
@RequiredArgsConstructor
public class PaiementController {

    private final PaiementService paiementService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaiementResponse initier(@Valid @RequestBody PaiementRequest request) {
        return paiementService.initier(request);
    }

    @GetMapping("/{id}")
    public PaiementResponse trouver(@PathVariable Long id) {
        return paiementService.trouver(id);
    }

    @GetMapping
    public List<PaiementResponse> listerParClient(@RequestParam Long clientId) {
        return paiementService.listerParClient(clientId);
    }

    @PatchMapping("/{id}/confirmer")
    public PaiementResponse confirmer(@PathVariable Long id) {
        return paiementService.confirmer(id);
    }

    @PatchMapping("/{id}/echec")
    public PaiementResponse echouer(@PathVariable Long id) {
        return paiementService.echouer(id);
    }

    @PostMapping("/{id}/remboursements")
    @ResponseStatus(HttpStatus.CREATED)
    public PaiementResponse rembourser(@PathVariable Long id,
                                       @Valid @RequestBody RemboursementRequest request) {
        return paiementService.rembourser(id, request);
    }

    @GetMapping("/{id}/facture")
    public FactureResponse facture(@PathVariable Long id) {
        return paiementService.trouverFacture(id);
    }
}