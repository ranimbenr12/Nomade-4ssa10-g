package tn.esprit.restaurant.dto.soiree;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SoireeThemeRequest(

        @NotNull(message = "restaurantId est obligatoire")
        @Positive(message = "restaurantId doit être positif")
        Long restaurantId,

        @NotBlank(message = "titre est obligatoire")
        @Size(max = 120, message = "titre : 120 caractères maximum")
        String titre,

        @NotBlank(message = "theme est obligatoire")
        @Size(max = 100, message = "theme : 100 caractères maximum")
        String theme,

        @NotNull(message = "dateHeure est obligatoire (format AAAA-MM-JJTHH:mm:ss)")
        LocalDateTime dateHeure,

        @NotNull(message = "prixParPersonne est obligatoire")
        @PositiveOrZero(message = "prixParPersonne doit être >= 0")
        BigDecimal prixParPersonne,

        @NotNull(message = "placesTotal est obligatoire")
        @Positive(message = "placesTotal doit être > 0")
        Integer placesTotal
) {
}