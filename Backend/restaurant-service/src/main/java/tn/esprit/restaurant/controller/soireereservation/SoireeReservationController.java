package tn.esprit.restaurant.controller.soireereservation;

import java.util.UUID;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.esprit.restaurant.dto.soireereservation.SoireeReservationRequest;
import tn.esprit.restaurant.dto.soireereservation.SoireeReservationResponse;
import tn.esprit.restaurant.service.soireereservation.SoireeReservationService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/soiree-reservations")
@Tag(name = "Réservations de soirées")
public class SoireeReservationController {

    private final SoireeReservationService service;

    public SoireeReservationController(SoireeReservationService service) {
        this.service = service;
    }

    // GET /api/soiree-reservations?soireeId=...&clientId=...  (filtres optionnels)
    @GetMapping
    public List<SoireeReservationResponse> findAll(@RequestParam(required = false) Long soireeId,
                                                   @RequestParam(required = false) UUID clientId) {
        return service.findAll(soireeId, clientId);
    }

    // GET /api/soiree-reservations/{id}
    @GetMapping("/{id}")
    public SoireeReservationResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    // POST /api/soiree-reservations  → 201 Created
    @PostMapping
    public ResponseEntity<SoireeReservationResponse> create(@Valid @RequestBody SoireeReservationRequest request) {
        SoireeReservationResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    // PUT /api/soiree-reservations/{id}
    @PutMapping("/{id}")
    public SoireeReservationResponse update(@PathVariable Long id,
                                            @Valid @RequestBody SoireeReservationRequest request) {
        return service.update(id, request);
    }

    // PATCH /api/soiree-reservations/{id}/annuler  → statut ANNULEE, places rendues
    @PatchMapping("/{id}/annuler")
    public SoireeReservationResponse annuler(@PathVariable Long id) {
        return service.annuler(id);
    }

    // DELETE /api/soiree-reservations/{id}  → 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}