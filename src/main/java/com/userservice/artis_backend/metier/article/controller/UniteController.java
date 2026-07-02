package com.userservice.artis_backend.metier.article.controller;

import com.userservice.artis_backend.metier.article.dto.UniteRequest;
import com.userservice.artis_backend.metier.article.dto.UniteResponse;
import com.userservice.artis_backend.metier.article.service.UniteService;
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
@RequestMapping("/api/unites")
@RequiredArgsConstructor
@Tag(name = "Unites", description = "Gestion des unites de mesure du tenant")
public class UniteController {

    private final UniteService service;

    @Operation(summary = "Lister les unites", description = "Retourne toutes les unites de mesure du tenant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des unites"),
            @ApiResponse(responseCode = "401", description = "Token JWT manquant ou invalide")
    })
    @GetMapping
    public ResponseEntity<List<UniteResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @Operation(summary = "Trouver une unite par ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Unite trouvee"),
            @ApiResponse(responseCode = "404", description = "Unite non trouvee")
    })
    @GetMapping("/{id}")
    public ResponseEntity<UniteResponse> findById(
            @Parameter(description = "ID de l unite") @PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(summary = "Creer une unite", description = "Cree une nouvelle unite de mesure")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Unite creee avec succes"),
            @ApiResponse(responseCode = "400", description = "Donnees invalides"),
            @ApiResponse(responseCode = "401", description = "Token JWT manquant ou invalide")
    })
    @PostMapping
    public ResponseEntity<UniteResponse> create(@Valid @RequestBody UniteRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @Operation(summary = "Modifier une unite", description = "Met a jour les informations d une unite existante")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Unite modifiee avec succes"),
            @ApiResponse(responseCode = "404", description = "Unite non trouvee")
    })
    @PutMapping("/{id}")
    public ResponseEntity<UniteResponse> update(
            @Parameter(description = "ID de l unite") @PathVariable Long id,
            @Valid @RequestBody UniteRequest req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    @Operation(summary = "Supprimer une unite", description = "Supprime definitivement une unite de mesure")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Unite supprimee"),
            @ApiResponse(responseCode = "404", description = "Unite non trouvee")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID de l unite") @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}