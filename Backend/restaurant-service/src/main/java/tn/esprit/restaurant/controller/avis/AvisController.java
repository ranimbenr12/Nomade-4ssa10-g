package tn.esprit.restaurant.controller.avis;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.esprit.restaurant.dto.avis.AvisRequest;
import tn.esprit.restaurant.dto.avis.AvisResponse;
import tn.esprit.restaurant.service.avis.AvisService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/avis")
@Tag(name = "Avis")
public class AvisController {

    private final AvisService service;

    public AvisController(AvisService service) {
        this.service = service;
    }

    // GET /api/avis?restaurantId=...  (filtre optionnel)
    @GetMapping
    public List<AvisResponse> findAll(@RequestParam(required = false) Long restaurantId) {
        return service.findAll(restaurantId);
    }

    // GET /api/avis/{id}
    @GetMapping("/{id}")
    public AvisResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    // POST /api/avis  → 201 Created
    @PostMapping
    public ResponseEntity<AvisResponse> create(@Valid @RequestBody AvisRequest request) {
        AvisResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    // PUT /api/avis/{id}
    @PutMapping("/{id}")
    public AvisResponse update(@PathVariable Long id, @Valid @RequestBody AvisRequest request) {
        return service.update(id, request);
    }

    // DELETE /api/avis/{id}  → 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}