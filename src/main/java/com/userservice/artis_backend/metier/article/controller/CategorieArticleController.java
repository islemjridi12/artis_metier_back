package com.userservice.artis_backend.metier.article.controller;

import com.userservice.artis_backend.metier.article.dto.CategorieArticleRequest;
import com.userservice.artis_backend.metier.article.dto.CategorieArticleResponse;
import com.userservice.artis_backend.metier.article.service.CategorieArticleService;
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
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "Gestion des categories d articles du tenant")
public class CategorieArticleController {

    private final CategorieArticleService service;

    @Operation(
            summary = "Lister les categories",
            description = "Retourne toutes les categories. Filtrable par groupe."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des categories"),
            @ApiResponse(responseCode = "401", description = "Token JWT manquant ou invalide")
    })
    @GetMapping
    public ResponseEntity<List<CategorieArticleResponse>> findAll(
            @Parameter(description = "Filtrer par ID groupe") @RequestParam(required = false) Long groupeId) {
        if (groupeId != null) return ResponseEntity.ok(service.findByGroupe(groupeId));
        return ResponseEntity.ok(service.findAll());
    }

    @Operation(summary = "Trouver une categorie par ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categorie trouvee"),
            @ApiResponse(responseCode = "404", description = "Categorie non trouvee")
    })
    @GetMapping("/{id}")
    public ResponseEntity<CategorieArticleResponse> findById(
            @Parameter(description = "ID de la categorie") @PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(
            summary = "Creer une categorie",
            description = "Cree une nouvelle categorie rattachee a un groupe"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Categorie creee avec succes"),
            @ApiResponse(responseCode = "400", description = "Donnees invalides"),
            @ApiResponse(responseCode = "401", description = "Token JWT manquant ou invalide")
    })
    @PostMapping
    public ResponseEntity<CategorieArticleResponse> create(
            @Valid @RequestBody CategorieArticleRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @Operation(
            summary = "Modifier une categorie",
            description = "Met a jour les informations d une categorie existante"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categorie modifiee avec succes"),
            @ApiResponse(responseCode = "404", description = "Categorie non trouvee")
    })
    @PutMapping("/{id}")
    public ResponseEntity<CategorieArticleResponse> update(
            @Parameter(description = "ID de la categorie") @PathVariable Long id,
            @Valid @RequestBody CategorieArticleRequest req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    @Operation(
            summary = "Supprimer une categorie",
            description = "Supprime definitivement une categorie"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Categorie supprimee"),
            @ApiResponse(responseCode = "404", description = "Categorie non trouvee")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID de la categorie") @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}