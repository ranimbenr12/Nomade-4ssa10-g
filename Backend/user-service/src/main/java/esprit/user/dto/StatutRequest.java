package esprit.user.dto;

import esprit.user.entity.StatutCompte;
import jakarta.validation.constraints.NotNull;

public record StatutRequest(@NotNull StatutCompte statut) {
}
