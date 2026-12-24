package tn.esprit.hotel.payment.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.hotel.payment.dto.PaiementRequest;
import tn.esprit.hotel.payment.dto.PaiementResponse;
import tn.esprit.hotel.payment.service.PaiementService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/paiements")
@RequiredArgsConstructor
@Tag(name = "Paiements")
public class PaiementController {

    private final PaiementService paiementService;

    @GetMapping
    public List<PaiementResponse> lister(@RequestParam(required = false) UUID reservationId) {
        return paiementService.lister(reservationId);
    }

    @GetMapping("/{id}")
    public PaiementResponse trouver(@PathVariable UUID id) {
        return paiementService.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaiementResponse creer(@Valid @RequestBody PaiementRequest request) {
        return paiementService.creer(request);
    }

    // ex. PATCH /api/paiements/{id}/payer?methode=CARTE
    @PatchMapping("/{id}/payer")
    public PaiementResponse payer(@PathVariable UUID id, @RequestParam(required = false) String methode) {
        return paiementService.payer(id, methode);
    }

    @PatchMapping("/{id}/echouer")
    public PaiementResponse echouer(@PathVariable UUID id) {
        return paiementService.echouer(id);
    }
}
