package esprit.user.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record UtilisateurUpdateRequest(
        @Size(max = 100) String prenom,
        @Size(max = 100) String nom,
        @Size(max = 20) String telephone,
        @Past LocalDate dateNaissance,
        @Size(max = 60) String nationalite,
        @Size(max = 10) String langue,
        @Size(max = 255) String photoProfilUrl,
        @Valid AdresseDto adresse
) {
}
