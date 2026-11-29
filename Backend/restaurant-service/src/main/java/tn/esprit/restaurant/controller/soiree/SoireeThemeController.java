package tn.esprit.restaurant.controller.soiree;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.esprit.restaurant.dto.soiree.SoireeThemeRequest;
import tn.esprit.restaurant.dto.soiree.SoireeThemeResponse;
import tn.esprit.restaurant.service.soiree.SoireeThemeService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/soirees")
@Tag(name = "Soirées à thème")
public class SoireeThemeController {

    private final SoireeThemeService service;

    public SoireeThemeController(SoireeThemeService service) {
        this.service = service;
    }

    // GET /api/soirees?restaurantId=...  (filtre optionnel)
    @GetMapping
    public List<SoireeThemeResponse> findAll(@RequestParam(required = false) Long restaurantId) {
        return service.findAll(restaurantId);
    }

    // GET /api/soirees/{id}
    @GetMapping("/{id}")
    public SoireeThemeResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    // POST /api/soirées  → 201 Created
    @PostMapping
    public ResponseEntity<SoireeThemeResponse> create(@Valid @RequestBody SoireeThemeRequest request) {
        SoireeThemeResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    // PUT /api/soirees/{id}
    @PutMapping("/{id}")
    public SoireeThemeResponse update(@PathVariable Long id, @Valid @RequestBody SoireeThemeRequest request) {
        return service.update(id, request);
    }

    // DELETE /api/soirees/{id}  → 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}