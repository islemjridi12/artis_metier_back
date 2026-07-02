package com.userservice.artis_backend.metier.commande.controller;

import com.userservice.artis_backend.metier.commande.dto.CommandeRequest;
import com.userservice.artis_backend.metier.commande.dto.CommandeResponse;
import com.userservice.artis_backend.metier.commande.service.CommandeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/commandes")
@RequiredArgsConstructor
@Tag(name = "Commandes", description = "Gestion des commandes de vente du tenant")
public class CommandeController {

    private final CommandeService service;

    @Operation(
            summary = "Lister les commandes",
            description = "Retourne toutes les commandes du tenant. Filtrable par client."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des commandes"),
            @ApiResponse(responseCode = "401", description = "Token JWT manquant ou invalide")
    })
    @GetMapping
    public ResponseEntity<List<CommandeResponse>> findAll(
            @Parameter(description = "Filtrer par ID client") @RequestParam(required = false) Long clientId) {
        if (clientId != null) return ResponseEntity.ok(service.findByClient(clientId));
        return ResponseEntity.ok(service.findAll());
    }

    @Operation(summary = "Trouver une commande par ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Commande trouvee"),
            @ApiResponse(responseCode = "404", description = "Commande non trouvee")
    })
    @GetMapping("/{id}")
    public ResponseEntity<CommandeResponse> findById(
            @Parameter(description = "ID de la commande") @PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(
            summary = "Creer une commande",
            description = "Cree une nouvelle commande de vente avec ses lignes. Le numero est genere automatiquement."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Commande creee avec succes"),
            @ApiResponse(responseCode = "400", description = "Donnees invalides"),
            @ApiResponse(responseCode = "401", description = "Token JWT manquant ou invalide")
    })
    @PostMapping
    public ResponseEntity<CommandeResponse> create(@Valid @RequestBody CommandeRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @Operation(
            summary = "Modifier une commande",
            description = "Met a jour les informations d une commande existante et ses lignes"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Commande modifiee avec succes"),
            @ApiResponse(responseCode = "404", description = "Commande non trouvee")
    })
    @PutMapping("/{id}")
    public ResponseEntity<CommandeResponse> update(
            @Parameter(description = "ID de la commande") @PathVariable Long id,
            @Valid @RequestBody CommandeRequest req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    @Operation(
            summary = "Supprimer une commande",
            description = "Supprime definitivement une commande et ses lignes"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Commande supprimee"),
            @ApiResponse(responseCode = "404", description = "Commande non trouvee")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID de la commande") @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}