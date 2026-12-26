package com.nomade.transport.dto;

import com.nomade.transport.enums.*;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/** Corps des requêtes (validés -> 400 si invalides). Les exemples pré-remplissent « Try it out ». */
public final class TransportDtos {

    private TransportDtos() {
    }

    @Schema(name = "VehiculeRequest")
    public record VehiculeRequest(
            @Schema(example = "10", description = "Loueur partenaire (id User Service)") @NotNull Long partenaireId,
            @Schema(example = "Kia") @NotBlank String marque,
            @Schema(example = "Picanto") @NotBlank String modele,
            @Schema(example = "215 TU 4521") @NotBlank String immatriculation,
            @Schema(example = "ECONOMIQUE") @NotNull CategorieVehicule categorie,
            @Schema(example = "5", minimum = "1", maximum = "9", requiredMode = Schema.RequiredMode.REQUIRED) @Min(1) @Max(9) int nombrePlaces,
            @Schema(example = "MANUELLE") @NotNull BoiteVitesse boiteVitesse,
            @Schema(example = "ESSENCE") @NotNull Carburant carburant,
            @Schema(example = "90.00") @NotNull @Positive BigDecimal prixParJour,
            @Schema(example = "Hammamet") @NotBlank String ville) {
    }

    @Schema(name = "LocationRequest")
    public record LocationRequest(
            @Schema(example = "1", description = "Client (id User Service)") @NotNull Long clientId,
            @Schema(example = "1") @NotNull Long vehiculeId,
            @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6",
                    description = "Réservation d'hôtel liée (UUID Booking Service), optionnelle. "
                            + "Si elle est fournie, Transport appelle Booking (OpenFeign) pour vérifier le séjour.")
            UUID reservationHotelId,
            @Schema(example = "2027-07-01") @NotNull @FutureOrPresent LocalDate dateDebut,
            @Schema(example = "2027-07-05") @NotNull LocalDate dateFin,
            @Schema(example = "Aéroport Enfidha") @NotBlank String lieuPrise,
            @Schema(example = "Hôtel Hammamet") @NotBlank String lieuRetour) {
    }

    @Schema(name = "NavetteRequest")
    public record NavetteRequest(
            @Schema(example = "20", description = "Transporteur partenaire (id User Service)") @NotNull Long partenaireId,
            @Schema(example = "5", description = "Hôtel desservi (id Booking Service)") @NotNull Long hotelId,
            @Schema(example = "ENFIDHA") @NotNull Aeroport aeroport,
            @Schema(example = "AEROPORT_VERS_HOTEL") @NotNull Direction direction,
            @Schema(example = "8", minimum = "1", requiredMode = Schema.RequiredMode.REQUIRED) @Min(1) int capacite,
            @Schema(example = "25.00") @NotNull @Positive BigDecimal prixParPersonne) {
    }

    @Schema(name = "ReservationNavetteRequest")
    public record ReservationNavetteRequest(
            @Schema(example = "1") @NotNull Long clientId,
            @Schema(example = "2027-07-01T14:30:00") @NotNull @Future LocalDateTime dateHeure,
            @Schema(example = "TU 745") String numeroVol,
            @Schema(example = "3", minimum = "1", requiredMode = Schema.RequiredMode.REQUIRED) @Min(1) int nombrePassagers) {
    }

    /** Seules transitions possibles via le PATCH /statut. */
    public enum StatutCible {
        CONFIRMEE, ANNULEE
    }

    @Schema(name = "StatutRequest", description = "CONFIRMEE pour confirmer, ANNULEE pour annuler")
    public record StatutRequest(
            @Schema(example = "CONFIRMEE") @NotNull StatutCible statut) {
    }

    @Schema(name = "NavetteDisponible")
    public record NavetteDisponible(
            Long id, Long hotelId, Aeroport aeroport, Direction direction,
            int capacite, BigDecimal prixParPersonne,
            @Schema(description = "Calculé seulement si dateHeure est fourni") Integer placesRestantes) {
    }

    /** Réponse de GET /locations/suggestions : séjour lu dans Booking + véhicules libres pendant le séjour. */
    @Schema(name = "SuggestionTransport")
    public record SuggestionTransport(
            @Schema(description = "Séjour renvoyé par Booking (appel synchrone OpenFeign)")
            com.nomade.transport.client.StayInfo sejour,
            @Schema(description = "Véhicules disponibles dans la ville de l'hôtel pendant le séjour")
            List<com.nomade.transport.entity.Vehicule> vehiculesDisponibles) {
    }
}
