package tn.esprit.restaurant.controller.restaurant;

import java.util.UUID;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.esprit.restaurant.dto.avis.AvisResponse;
import tn.esprit.restaurant.dto.menu.MenuResponse;
import tn.esprit.restaurant.dto.restaurant.RestaurantRequest;
import tn.esprit.restaurant.dto.restaurant.RestaurantResponse;
import tn.esprit.restaurant.service.avis.AvisService;
import tn.esprit.restaurant.service.menu.MenuService;
import tn.esprit.restaurant.service.restaurant.RestaurantService;
import tn.esprit.restaurant.dto.restaurant.ResidentResponse;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
@Tag(name = "Restaurants VIP")
public class RestaurantController {

    private final RestaurantService service;
    private final MenuService menuService;
    private final AvisService avisService;

    public RestaurantController(RestaurantService service, MenuService menuService, AvisService avisService) {
        this.service = service;
        this.menuService = menuService;
        this.avisService = avisService;
    }

    // GET /api/restaurants?hotelId=1&typeCuisine=Méditerranéenne  (filtres optionnels)
    @GetMapping
    public List<RestaurantResponse> findAll(@RequestParam(required = false) UUID hotelId,
                                            @RequestParam(required = false) String typeCuisine) {
        return service.findAll(hotelId, typeCuisine);
    }

    // GET /api/restaurants/{id}
    @GetMapping("/{id}")
    public RestaurantResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    // GET /api/restaurants/{id}/menus  → les menus d'un restaurant
    @GetMapping("/{id}/menus")
    public List<MenuResponse> findMenus(@PathVariable Long id) {
        return menuService.findByRestaurant(id);
    }

    // GET /api/restaurants/{id}/avis  → les avis d'un restaurant
    @GetMapping("/{id}/avis")
    public List<AvisResponse> findAvis(@PathVariable Long id) {
        return avisService.findByRestaurant(id);
    }

    // GET /api/restaurants/{id}/resident?clientId=...  → "Êtes-vous résident ?" (appel Feign vers Booking)
    // 200 résident (réduction + formule) · 403 pas de séjour · 404 restaurant inconnu · 503 Booking indisponible
    @GetMapping("/{id}/resident")
    public ResidentResponse verifierResident(@PathVariable Long id, @RequestParam UUID clientId) {
        return service.verifierResident(id, clientId);
    }

    // POST /api/restaurants  → 201 Created
    @PostMapping
    public ResponseEntity<RestaurantResponse> create(@Valid @RequestBody RestaurantRequest request) {
        RestaurantResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    // PUT /api/restaurants/{id}
    @PutMapping("/{id}")
    public RestaurantResponse update(@PathVariable Long id, @Valid @RequestBody RestaurantRequest request) {
        return service.update(id, request);
    }

    // DELETE /api/restaurants/{id}  → 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}