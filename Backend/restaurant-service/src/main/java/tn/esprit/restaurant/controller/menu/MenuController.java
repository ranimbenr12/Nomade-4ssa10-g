package tn.esprit.restaurant.controller.menu;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.esprit.restaurant.dto.menu.MenuRequest;
import tn.esprit.restaurant.dto.menu.MenuResponse;
import tn.esprit.restaurant.dto.plat.PlatResponse;
import tn.esprit.restaurant.service.menu.MenuService;
import tn.esprit.restaurant.service.plat.PlatService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/menus")
@Tag(name = "Menus")
public class MenuController {

    private final MenuService service;
    private final PlatService platService;

    public MenuController(MenuService service, PlatService platService) {
        this.service = service;
        this.platService = platService;
    }

    // GET /api/menus?restaurantId=...  (filtre optionnel)
    @GetMapping
    public List<MenuResponse> findAll(@RequestParam(required = false) Long restaurantId) {
        return service.findAll(restaurantId);
    }

    // GET /api/menus/{id}
    @GetMapping("/{id}")
    public MenuResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    // GET /api/menus/{id}/plats  → les plats d'un menu
    @GetMapping("/{id}/plats")
    public List<PlatResponse> findPlats(@PathVariable Long id) {
        return platService.findByMenu(id);
    }

    // POST /api/menus  → 201 Created
    @PostMapping
    public ResponseEntity<MenuResponse> create(@Valid @RequestBody MenuRequest request) {
        MenuResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    // PUT /api/menus/{id}
    @PutMapping("/{id}")
    public MenuResponse update(@PathVariable Long id, @Valid @RequestBody MenuRequest request) {
        return service.update(id, request);
    }

    // DELETE /api/menus/{id}  → 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}