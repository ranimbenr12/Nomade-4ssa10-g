package tn.esprit.restaurant.controller.reservation;

import java.util.UUID;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.esprit.restaurant.dto.reservation.TableReservationRequest;
import tn.esprit.restaurant.dto.reservation.TableReservationResponse;
import tn.esprit.restaurant.service.reservation.TableReservationService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/table-reservations")
@Tag(name = "Réservations de table")
public class TableReservationController {

    private final TableReservationService service;

    public TableReservationController(TableReservationService service) {
        this.service = service;
    }

    // GET /api/table-reservations?restaurantId=...&clientId=...  (filtres optionnels)
    @GetMapping
    public List<TableReservationResponse> findAll(@RequestParam(required = false) Long restaurantId,
                                                  @RequestParam(required = false) UUID clientId) {
        return service.findAll(restaurantId, clientId);
    }

    // GET /api/table-reservations/{id}
    @GetMapping("/{id}")
    public TableReservationResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    // POST /api/table-reservations  → 201 Created
    @PostMapping
    public ResponseEntity<TableReservationResponse> create(@Valid @RequestBody TableReservationRequest request) {
        TableReservationResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    // PUT /api/table-reservations/{id}
    @PutMapping("/{id}")
    public TableReservationResponse update(@PathVariable Long id, @Valid @RequestBody TableReservationRequest request) {
        return service.update(id, request);
    }

    // DELETE /api/table-reservations/{id}  → 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}