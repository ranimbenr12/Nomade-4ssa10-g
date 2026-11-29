package esprit.user.controller;

import esprit.user.dto.StatutRequest;
import esprit.user.dto.UtilisateurCreateRequest;
import esprit.user.dto.UtilisateurResponse;
import esprit.user.dto.UtilisateurUpdateRequest;
import esprit.user.entity.Role;
import esprit.user.entity.StatutCompte;
import esprit.user.service.UtilisateurService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UtilisateurController {

    private final UtilisateurService service;

    public UtilisateurController(UtilisateurService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<UtilisateurResponse> creer(@Valid @RequestBody UtilisateurCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.creer(req));
    }

    // Temporaire : le keycloakId est lu dans l'en-tête. Sera remplacé par le "sub" du jeton JWT.
    @GetMapping("/me")
    public UtilisateurResponse moi(@RequestHeader("X-Keycloak-Id") String keycloakId) {
        return service.trouverMoi(keycloakId);
    }

    @PutMapping("/me")
    public UtilisateurResponse modifierMoi(@RequestHeader("X-Keycloak-Id") String keycloakId,
                                           @Valid @RequestBody UtilisateurUpdateRequest req) {
        return service.modifierMoi(keycloakId, req);
    }

    @GetMapping
    public List<UtilisateurResponse> lister(@RequestParam(required = false) Role role,
                                            @RequestParam(required = false) StatutCompte statut) {
        return service.lister(role, statut);
    }

    @GetMapping("/{id}")
    public UtilisateurResponse trouver(@PathVariable UUID id) {
        return service.trouverParId(id);
    }

    @PatchMapping("/{id}/validation")
    public UtilisateurResponse valider(@PathVariable UUID id) {
        return service.valider(id);
    }

    @PatchMapping("/{id}/statut")
    public UtilisateurResponse changerStatut(@PathVariable UUID id, @Valid @RequestBody StatutRequest req) {
        return service.changerStatut(id, req.statut());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable UUID id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
