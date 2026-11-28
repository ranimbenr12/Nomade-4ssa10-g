package com.nomade.transport.controller;

import com.nomade.transport.dto.TransportDtos.LocationRequest;
import com.nomade.transport.dto.TransportDtos.StatutRequest;
import com.nomade.transport.dto.TransportDtos.VehiculeRequest;
import com.nomade.transport.entity.LocationVoiture;
import com.nomade.transport.entity.Vehicule;
import com.nomade.transport.exception.ApiError;
import com.nomade.transport.service.LocationVoitureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Location de voitures", description = "Véhicules des loueurs partenaires et locations")
public class VehiculeLocationController {

    private final LocationVoitureService service;

    public VehiculeLocationController(LocationVoitureService service) {
        this.service = service;
    }

    @PostMapping("/vehicules")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(operationId = "ajouterVehicule", summary = "Ajouter un véhicule")
    @ApiResponse(responseCode = "201", description = "Véhicule créé")
    @ApiResponse(responseCode = "400", description = "Données invalides",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Immatriculation déjà enregistrée",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    public Vehicule ajouter(@Valid @RequestBody VehiculeRequest req) {
        return service.ajouterVehicule(req);
    }

    @GetMapping("/vehicules")
    @Operation(operationId = "chercherVehiculesDisponibles",
            summary = "Chercher les véhicules disponibles dans une ville sur une période")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules disponibles (vide si aucun)")
    @ApiResponse(responseCode = "400", description = "Paramètre manquant ou date de fin avant la date de début",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    public List<Vehicule> disponibles(
            @Parameter(description = "Ville de prise en charge", example = "Hammamet")
            @RequestParam String ville,
            @Parameter(description = "Date de début (AAAA-MM-JJ)", example = "2027-07-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @Parameter(description = "Date de fin (AAAA-MM-JJ), après la date de début", example = "2027-07-05")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return service.chercherDisponibles(ville, debut, fin);
    }

    @PostMapping("/locations")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(operationId = "louerVoiture", summary = "Louer une voiture",
            description = "Crée une location EN_ATTENTE. montantTotal = prixParJour × nombre de jours.")
    @ApiResponse(responseCode = "201", description = "Location créée (statut EN_ATTENTE)")
    @ApiResponse(responseCode = "400", description = "Données invalides",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Véhicule déjà loué sur ces dates",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    public LocationVoiture louer(@Valid @RequestBody LocationRequest req) {
        return service.louer(req);
    }

    @PatchMapping("/locations/{id}/statut")
    @Operation(operationId = "changerStatutLocation", summary = "Confirmer ou annuler une location")
    @ApiResponse(responseCode = "200", description = "Statut mis à jour")
    @ApiResponse(responseCode = "400", description = "Statut non accepté ou transition invalide (ex. confirmer deux fois)",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Location introuvable",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    public LocationVoiture statut(@Parameter(description = "Id de la location", example = "1") @PathVariable Long id,
                                  @Valid @RequestBody StatutRequest req) {
        return service.changerStatut(id, req);
    }
}
