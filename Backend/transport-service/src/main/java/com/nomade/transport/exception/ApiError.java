package com.nomade.transport.exception;

import io.swagger.v3.oas.annotations.media.Schema;

/** Corps JSON renvoyé pour toutes les erreurs (400, 404, 409). Documenté dans Swagger. */
@Schema(name = "ApiError", description = "Réponse d'erreur")
public record ApiError(
        @Schema(example = "2026-11-28T19:30:00") String timestamp,
        @Schema(example = "409") int status,
        @Schema(example = "Conflict") String error,
        @Schema(example = "Véhicule déjà loué sur ces dates") String message) {
}
