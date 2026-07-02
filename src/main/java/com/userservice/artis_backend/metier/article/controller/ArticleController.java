package com.userservice.artis_backend.metier.article.controller;

import com.userservice.artis_backend.metier.article.dto.ArticleRequest;
import com.userservice.artis_backend.metier.article.dto.ArticleResponse;
import com.userservice.artis_backend.metier.article.service.ArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Articles", description = "Gestion du catalogue articles du tenant")
public class ArticleController {

    private final ArticleService service;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Operation(
            summary = "Lister les articles",
            description = "Retourne tous les articles du tenant. Filtrable par categorie ou groupe."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des articles"),
            @ApiResponse(responseCode = "401", description = "Token JWT manquant ou invalide")
    })
    @GetMapping
    public ResponseEntity<List<ArticleResponse>> findAll(
            @Parameter(description = "Filtrer par ID categorie") @RequestParam(required = false) Long categorieId,
            @Parameter(description = "Filtrer par ID groupe") @RequestParam(required = false) Long groupeId) {

        if (categorieId != null) return ResponseEntity.ok(service.findByCategorie(categorieId));
        if (groupeId != null) return ResponseEntity.ok(service.findByGroupe(groupeId));
        return ResponseEntity.ok(service.findAll());
    }

    @Operation(summary = "Trouver un article par ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Article trouve"),
            @ApiResponse(responseCode = "404", description = "Article non trouve")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ArticleResponse> findById(
            @Parameter(description = "ID de l article") @PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(
            summary = "Creer un article",
            description = "Cree un nouvel article dans le catalogue du tenant"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Article cree avec succes"),
            @ApiResponse(responseCode = "400", description = "Donnees invalides"),
            @ApiResponse(responseCode = "401", description = "Token JWT manquant ou invalide")
    })
    @PostMapping
    public ResponseEntity<ArticleResponse> create(@Valid @RequestBody ArticleRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @Operation(
            summary = "Modifier un article",
            description = "Met a jour les informations d un article existant"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Article modifie avec succes"),
            @ApiResponse(responseCode = "404", description = "Article non trouve")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ArticleResponse> update(
            @Parameter(description = "ID de l article") @PathVariable Long id,
            @Valid @RequestBody ArticleRequest req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    @Operation(
            summary = "Supprimer un article",
            description = "Supprime definitivement un article du catalogue"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Article supprime"),
            @ApiResponse(responseCode = "404", description = "Article non trouve")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID de l article") @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Upload image article",
            description = "Telecharge une image pour un article et retourne l URL d acces"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Image uploadee, retourne imageUrl"),
            @ApiResponse(responseCode = "500", description = "Erreur lors de l upload")
    })
    @PostMapping(value = "/upload-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadImage(
            @Parameter(description = "Fichier image (jpg, png)") @RequestParam("file") MultipartFile file) {
        try {
            java.io.File dir = new java.io.File(uploadDir);
            if (!dir.exists()) dir.mkdirs();

            String filename = java.util.UUID.randomUUID() + "_" + file.getOriginalFilename();
            java.nio.file.Path path = java.nio.file.Paths.get(uploadDir, filename);
            java.nio.file.Files.write(path, file.getBytes());

            String imageUrl = "/images/" + filename;
            log.info("[UPLOAD] Image saved -> {}", path);
            return ResponseEntity.ok(java.util.Map.of("imageUrl", imageUrl));

        } catch (Exception e) {
            log.error("[UPLOAD] Error -> {}", e.getMessage());
            return ResponseEntity.status(500).body(java.util.Map.of("error", e.getMessage()));
        }
    }
}