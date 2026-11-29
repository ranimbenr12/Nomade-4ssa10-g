package esprit.user.dto;

import esprit.user.entity.Role;
import esprit.user.entity.StatutCompte;
import esprit.user.entity.Utilisateur;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record UtilisateurResponse(
        UUID id,
        String keycloakId,
        String prenom,
        String nom,
        String email,
        String telephone,
        LocalDate dateNaissance,
        String nationalite,
        String langue,
        String photoProfilUrl,
        Role role,
        StatutCompte statut,
        UUID hotelId,
        AdresseDto adresse,
        LocalDateTime dateCreation,
        LocalDateTime dateModification
) {
    public static UtilisateurResponse from(Utilisateur u) {
        return new UtilisateurResponse(
                u.getId(), u.getKeycloakId(), u.getPrenom(), u.getNom(), u.getEmail(),
                u.getTelephone(), u.getDateNaissance(), u.getNationalite(), u.getLangue(),
                u.getPhotoProfilUrl(), u.getRole(), u.getStatut(), u.getHotelId(),
                AdresseDto.from(u.getAdresse()), u.getDateCreation(), u.getDateModification());
    }
}
