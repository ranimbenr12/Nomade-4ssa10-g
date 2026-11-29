package esprit.user.service;

import esprit.user.dto.AdresseDto;
import esprit.user.dto.UtilisateurCreateRequest;
import esprit.user.dto.UtilisateurResponse;
import esprit.user.dto.UtilisateurUpdateRequest;
import esprit.user.entity.Role;
import esprit.user.entity.StatutCompte;
import esprit.user.entity.Utilisateur;
import esprit.user.exception.ConflictException;
import esprit.user.exception.ResourceNotFoundException;
import esprit.user.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class UtilisateurService {

    private final UtilisateurRepository repository;

    public UtilisateurService(UtilisateurRepository repository) {
        this.repository = repository;
    }

    // POST /users : CLIENT est actif tout de suite, SERVICE_HOTEL attend la validation d'un admin
    public UtilisateurResponse creer(UtilisateurCreateRequest req) {
        if (repository.existsByEmail(req.email()) || repository.existsByKeycloakId(req.keycloakId())) {
            throw new ConflictException("Un compte existe déjà avec cet email ou ce keycloakId");
        }
        Utilisateur u = new Utilisateur();
        u.setKeycloakId(req.keycloakId());
        u.setPrenom(req.prenom());
        u.setNom(req.nom());
        u.setEmail(req.email());
        u.setTelephone(req.telephone());
        u.setDateNaissance(req.dateNaissance());
        u.setNationalite(req.nationalite());
        u.setLangue(req.langue());
        u.setPhotoProfilUrl(req.photoProfilUrl());
        u.setRole(req.role());
        u.setHotelId(req.hotelId());
        u.setAdresse(req.adresse() == null ? null : req.adresse().toEntity());
        u.setStatut(req.role() == Role.SERVICE_HOTEL ? StatutCompte.EN_ATTENTE : StatutCompte.ACTIF);
        return UtilisateurResponse.from(repository.save(u));
    }

    @Transactional(readOnly = true)
    public UtilisateurResponse trouverParId(UUID id) {
        return UtilisateurResponse.from(getOrThrow(id));
    }

    @Transactional(readOnly = true)
    public UtilisateurResponse trouverMoi(String keycloakId) {
        return UtilisateurResponse.from(getOrThrowByKeycloakId(keycloakId));
    }

    @Transactional(readOnly = true)
    public List<UtilisateurResponse> lister(Role role, StatutCompte statut) {
        List<Utilisateur> resultats;
        if (role != null && statut != null) {
            resultats = repository.findByRoleAndStatut(role, statut);
        } else if (role != null) {
            resultats = repository.findByRole(role);
        } else if (statut != null) {
            resultats = repository.findByStatut(statut);
        } else {
            resultats = repository.findAll();
        }
        return resultats.stream().map(UtilisateurResponse::from).toList();
    }

    // PUT /users/me : le keycloakId vient du jeton, un utilisateur ne modifie que son propre profil
    public UtilisateurResponse modifierMoi(String keycloakId, UtilisateurUpdateRequest req) {
        Utilisateur u = getOrThrowByKeycloakId(keycloakId);
        appliquerModification(u, req);
        return UtilisateurResponse.from(repository.save(u));
    }

    // PATCH /users/{id}/validation : un admin valide un compte SERVICE_HOTEL
    public UtilisateurResponse valider(UUID id) {
        Utilisateur u = getOrThrow(id);
        if (u.getRole() != Role.SERVICE_HOTEL) {
            throw new ConflictException("Seuls les comptes SERVICE_HOTEL se valident");
        }
        if (u.getStatut() != StatutCompte.EN_ATTENTE) {
            throw new ConflictException("Le compte est déjà validé");
        }
        u.setStatut(StatutCompte.ACTIF);
        return UtilisateurResponse.from(repository.save(u));
    }

    // PATCH /users/{id}/statut : suspendre ou réactiver un compte
    public UtilisateurResponse changerStatut(UUID id, StatutCompte statut) {
        Utilisateur u = getOrThrow(id);
        u.setStatut(statut);
        return UtilisateurResponse.from(repository.save(u));
    }

    // DELETE /users/{id}
    public void supprimer(UUID id) {
        repository.delete(getOrThrow(id));
    }

    private void appliquerModification(Utilisateur u, UtilisateurUpdateRequest req) {
        if (req.prenom() != null) u.setPrenom(req.prenom());
        if (req.nom() != null) u.setNom(req.nom());
        if (req.telephone() != null) u.setTelephone(req.telephone());
        if (req.dateNaissance() != null) u.setDateNaissance(req.dateNaissance());
        if (req.nationalite() != null) u.setNationalite(req.nationalite());
        if (req.langue() != null) u.setLangue(req.langue());
        if (req.photoProfilUrl() != null) u.setPhotoProfilUrl(req.photoProfilUrl());
        if (req.adresse() != null) {
            AdresseDto a = req.adresse();
            u.setAdresse(a.toEntity());
        }
    }

    private Utilisateur getOrThrow(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur " + id + " introuvable"));
    }

    private Utilisateur getOrThrowByKeycloakId(String keycloakId) {
        return repository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun profil pour ce compte Keycloak"));
    }
}
