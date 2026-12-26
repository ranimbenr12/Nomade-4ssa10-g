package com.nomade.transport.controller;

import com.nomade.transport.dto.TransportDtos.NavetteDisponible;
import com.nomade.transport.dto.TransportDtos.NavetteRequest;
import com.nomade.transport.dto.TransportDtos.ReservationNavetteRequest;
import com.nomade.transport.dto.TransportDtos.StatutRequest;
import com.nomade.transport.entity.Navette;
import com.nomade.transport.entity.ReservationNavette;
import com.nomade.transport.enums.Aeroport;
import com.nomade.transport.enums.Direction;
import com.nomade.transport.exception.ApiError;
import com.nomade.transport.service.NavetteService;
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

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping(produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Navettes", description = "Navettes aéroport ↔ hôtel et réservations")
public class NavetteController {

    private final NavetteService service;

    public NavetteController(NavetteService service) {
        this.service = service;
    }

    @PostMapping("/navettes")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(operationId = "ajouterNavette", summary = "Ajouter une navette (transporteur partenaire)",
            description = "Endpoint d'administration ajouté pour alimenter la base pendant les tests")
    @ApiResponse(responseCode = "201", description = "Navette créée")
    @ApiResponse(responseCode = "400", description = "Données invalides",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    public Navette ajouter(@Valid @RequestBody NavetteRequest req) {
        return service.ajouterNavette(req);
    }

    @GetMapping("/navettes")
    @Operation(operationId = "chercherNavettes", summary = "Chercher une navette",
            description = "Si dateHeure est fourni, placesRestantes est calculé pour ce départ")
    @ApiResponse(responseCode = "200", description = "Navettes actives correspondantes (vide si aucune)")
    @ApiResponse(responseCode = "400", description = "Paramètre manquant ou valeur d'aéroport / direction inconnue",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    public List<NavetteDisponible> chercher(
            @Parameter(example = "ENFIDHA") @RequestParam Aeroport aeroport,
            @Parameter(example = "AEROPORT_VERS_HOTEL") @RequestParam Direction direction,
            @Parameter(description = "Départ (AAAA-MM-JJTHH:MM:SS), optionnel", example = "2027-07-01T14:30:00")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateHeure) {
        return service.chercher(aeroport, direction, dateHeure);
    }

    @PostMapping("/navettes/{id}/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(operationId = "reserverNavette", summary = "Réserver une navette",
            description = "montantTotal = prixParPersonne × nombrePassagers")
    @ApiResponse(responseCode = "201", description = "Réservation créée (statut EN_ATTENTE)")
    @ApiResponse(responseCode = "400", description = "Données invalides ou navette inactive",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Navette introuvable",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Navette complète pour ce départ",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    public ReservationNavette reserver(@Parameter(description = "Id de la navette", example = "1") @PathVariable Long id,
                                      @Valid @RequestBody ReservationNavetteRequest req) {
        return service.reserver(id, req);
    }

    @PatchMapping("/reservations-navette/{id}/statut")
    @Operation(operationId = "changerStatutReservationNavette",
            summary = "Confirmer ou annuler une réservation de navette",
            description = "Publie un message dans RabbitMQ (transportQueue).")
    @ApiResponse(responseCode = "200", description = "Statut mis à jour")
    @ApiResponse(responseCode = "400", description = "Statut non accepté ou transition invalide",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Réservation introuvable",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    public ReservationNavette statut(@Parameter(description = "Id de la réservation", example = "1") @PathVariable Long id,
                                     @Valid @RequestBody StatutRequest req) {
        return service.changerStatut(id, req);
    }
}
