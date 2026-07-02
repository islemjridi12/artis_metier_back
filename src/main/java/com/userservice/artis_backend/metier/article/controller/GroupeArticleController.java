package com.userservice.artis_backend.metier.article.controller;

import com.userservice.artis_backend.metier.article.dto.GroupeArticleRequest;
import com.userservice.artis_backend.metier.article.dto.GroupeArticleResponse;
import com.userservice.artis_backend.metier.article.service.GroupeArticleService;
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
@RequestMapping("/api/groupes")
@RequiredArgsConstructor
@Tag(name = "Groupes", description = "Gestion des groupes d articles du tenant")
public class GroupeArticleController {

    private final GroupeArticleService service;

    @Operation(summary = "Lister les groupes", description = "Retourne tous les groupes d articles du tenant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des groupes"),
            @ApiResponse(responseCode = "401", description = "Token JWT manquant ou invalide")
    })
    @GetMapping
    public ResponseEntity<List<GroupeArticleResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @Operation(summary = "Trouver un groupe par ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Groupe trouve"),
            @ApiResponse(responseCode = "404", description = "Groupe non trouve")
    })
    @GetMapping("/{id}")
    public ResponseEntity<GroupeArticleResponse> findById(
            @Parameter(description = "ID du groupe") @PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(summary = "Creer un groupe", description = "Cree un nouveau groupe d articles")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Groupe cree avec succes"),
            @ApiResponse(responseCode = "400", description = "Donnees invalides"),
            @ApiResponse(responseCode = "401", description = "Token JWT manquant ou invalide")
    })
    @PostMapping
    public ResponseEntity<GroupeArticleResponse> create(
            @Valid @RequestBody GroupeArticleRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @Operation(summary = "Modifier un groupe", description = "Met a jour les informations d un groupe existant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Groupe modifie avec succes"),
            @ApiResponse(responseCode = "404", description = "Groupe non trouve")
    })
    @PutMapping("/{id}")
    public ResponseEntity<GroupeArticleResponse> update(
            @Parameter(description = "ID du groupe") @PathVariable Long id,
            @Valid @RequestBody GroupeArticleRequest req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    @Operation(summary = "Supprimer un groupe", description = "Supprime definitivement un groupe d articles")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Groupe supprime"),
            @ApiResponse(responseCode = "404", description = "Groupe non trouve")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID du groupe") @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}