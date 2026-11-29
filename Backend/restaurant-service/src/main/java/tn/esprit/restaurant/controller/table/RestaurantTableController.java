package tn.esprit.restaurant.controller.table;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.esprit.restaurant.dto.table.RestaurantTableRequest;
import tn.esprit.restaurant.dto.table.RestaurantTableResponse;
import tn.esprit.restaurant.service.table.RestaurantTableService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tables")
@Tag(name = "Tables")
public class RestaurantTableController {

    private final RestaurantTableService service;

    public RestaurantTableController(RestaurantTableService service) {
        this.service = service;
    }

    // GET /api/tables?restaurantId=...  (filtre optionnel)
    @GetMapping
    public List<RestaurantTableResponse> findAll(@RequestParam(required = false) Long restaurantId) {
        return service.findAll(restaurantId);
    }

    // GET /api/tables/{id}
    @GetMapping("/{id}")
    public RestaurantTableResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    // POST /api/tables  → 201 Created
    @PostMapping
    public ResponseEntity<RestaurantTableResponse> create(@Valid @RequestBody RestaurantTableRequest request) {
        RestaurantTableResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    // PUT /api/tables/{id}
    @PutMapping("/{id}")
    public RestaurantTableResponse update(@PathVariable Long id, @Valid @RequestBody RestaurantTableRequest request) {
        return service.update(id, request);
    }

    // DELETE /api/tables/{id}  → 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}