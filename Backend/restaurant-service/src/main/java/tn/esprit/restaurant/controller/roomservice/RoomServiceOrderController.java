package tn.esprit.restaurant.controller.roomservice;

import java.util.UUID;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.esprit.restaurant.dto.roomservice.OrderStatusRequest;
import tn.esprit.restaurant.dto.roomservice.RoomServiceOrderRequest;
import tn.esprit.restaurant.dto.roomservice.RoomServiceOrderResponse;
import tn.esprit.restaurant.service.roomservice.RoomServiceOrderService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/room-service/orders")
@Tag(name = "Room service")
public class RoomServiceOrderController {

    private final RoomServiceOrderService service;

    public RoomServiceOrderController(RoomServiceOrderService service) {
        this.service = service;
    }

    // GET /api/room-service/orders?restaurantId=...&clientId=...&sejourId=...  (filtres optionnels)
    @GetMapping
    public List<RoomServiceOrderResponse> findAll(@RequestParam(required = false) Long restaurantId,
                                                  @RequestParam(required = false) UUID clientId,
                                                  @RequestParam(required = false) UUID sejourId) {
        return service.findAll(restaurantId, clientId, sejourId);
    }

    // GET /api/room-service/orders/{id}
    @GetMapping("/{id}")
    public RoomServiceOrderResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    // POST /api/room-service/orders  → 201 Created
    @PostMapping
    public ResponseEntity<RoomServiceOrderResponse> create(@Valid @RequestBody RoomServiceOrderRequest request) {
        RoomServiceOrderResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    // PUT /api/room-service/orders/{id}  (seulement si EN_ATTENTE)
    @PutMapping("/{id}")
    public RoomServiceOrderResponse update(@PathVariable Long id, @Valid @RequestBody RoomServiceOrderRequest request) {
        return service.update(id, request);
    }

    // PATCH /api/room-service/orders/{id}/status  → change l'état de la commande
    @PatchMapping("/{id}/status")
    public RoomServiceOrderResponse updateStatus(@PathVariable Long id, @Valid @RequestBody OrderStatusRequest request) {
        return service.updateStatus(id, request);
    }

    // DELETE /api/room-service/orders/{id}  → 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}