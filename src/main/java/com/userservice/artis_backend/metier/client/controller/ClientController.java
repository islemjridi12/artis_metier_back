package com.userservice.artis_backend.metier.client.controller;

import com.userservice.artis_backend.metier.client.dto.ClientRequest;
import com.userservice.artis_backend.metier.client.dto.ClientResponse;
import com.userservice.artis_backend.metier.client.service.ClientService;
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
@RequestMapping("/api/clients")
@RequiredArgsConstructor
@Tag(name = "Clients", description = "Gestion du fichier clients du tenant")
public class ClientController {

    private final ClientService service;

    @Operation(
            summary = "Lister les clients",
            description = "Retourne tous les clients du tenant. Recherche par nom/prenom/email possible."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des clients"),
            @ApiResponse(responseCode = "401", description = "Token JWT manquant ou invalide")
    })
    @GetMapping
    public ResponseEntity<List<ClientResponse>> findAll(
            @Parameter(description = "Terme de recherche (nom, prenom, email)") @RequestParam(required = false) String search) {
        if (search != null && !search.isBlank()) {
            return ResponseEntity.ok(service.search(search));
        }
        return ResponseEntity.ok(service.findAll());
    }

    @Operation(summary = "Trouver un client par ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Client trouve"),
            @ApiResponse(responseCode = "404", description = "Client non trouve")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ClientResponse> findById(
            @Parameter(description = "ID du client") @PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(summary = "Creer un client", description = "Cree un nouveau client dans le fichier clients")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Client cree avec succes"),
            @ApiResponse(responseCode = "400", description = "Donnees invalides"),
            @ApiResponse(responseCode = "401", description = "Token JWT manquant ou invalide")
    })
    @PostMapping
    public ResponseEntity<ClientResponse> create(@Valid @RequestBody ClientRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @Operation(summary = "Modifier un client", description = "Met a jour les informations d un client existant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Client modifie avec succes"),
            @ApiResponse(responseCode = "404", description = "Client non trouve")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ClientResponse> update(
            @Parameter(description = "ID du client") @PathVariable Long id,
            @Valid @RequestBody ClientRequest req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    @Operation(summary = "Supprimer un client", description = "Supprime definitivement un client")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Client supprime"),
            @ApiResponse(responseCode = "404", description = "Client non trouve")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID du client") @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}