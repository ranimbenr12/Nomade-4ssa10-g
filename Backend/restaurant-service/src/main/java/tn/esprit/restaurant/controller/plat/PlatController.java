package tn.esprit.restaurant.controller.plat;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.esprit.restaurant.dto.plat.PlatRequest;
import tn.esprit.restaurant.dto.plat.PlatResponse;
import tn.esprit.restaurant.entity.plat.PlatCategorie;
import tn.esprit.restaurant.service.plat.PlatService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/plats")
@Tag(name = "Plats")
public class PlatController {

    private final PlatService service;

    public PlatController(PlatService service) {
        this.service = service;
    }

    // GET /api/plats?menuId=...&categorie=...  (filtres optionnels)
    @GetMapping
    public List<PlatResponse> findAll(@RequestParam(required = false) Long menuId,
                                      @RequestParam(required = false) PlatCategorie categorie) {
        return service.findAll(menuId, categorie);
    }

    // GET /api/plats/{id}
    @GetMapping("/{id}")
    public PlatResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    // POST /api/plats  → 201 Created
    @PostMapping
    public ResponseEntity<PlatResponse> create(@Valid @RequestBody PlatRequest request) {
        PlatResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    // PUT /api/plats/{id}
    @PutMapping("/{id}")
    public PlatResponse update(@PathVariable Long id, @Valid @RequestBody PlatRequest request) {
        return service.update(id, request);
    }

    // DELETE /api/plats/{id}  → 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}