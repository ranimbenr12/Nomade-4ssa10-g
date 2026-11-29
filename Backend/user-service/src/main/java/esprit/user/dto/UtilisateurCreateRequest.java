package esprit.user.dto;

import esprit.user.entity.Role;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;

public record UtilisateurCreateRequest(
        @NotBlank @Size(max = 64) String keycloakId,
        @NotBlank @Size(max = 100) String prenom,
        @NotBlank @Size(max = 100) String nom,
        @NotBlank @Email @Size(max = 150) String email,
        @Size(max = 20) String telephone,
        @Past LocalDate dateNaissance,
        @Size(max = 60) String nationalite,
        @Size(max = 10) String langue,
        @Size(max = 255) String photoProfilUrl,
        @NotNull Role role,
        UUID hotelId,
        @Valid AdresseDto adresse
) {
}
