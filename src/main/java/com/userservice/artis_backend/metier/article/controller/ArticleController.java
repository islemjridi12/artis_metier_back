package com.userservice.artis_backend.metier.article.controller;

import com.userservice.artis_backend.metier.article.dto.ArticleRequest;
import com.userservice.artis_backend.metier.article.dto.ArticleResponse;
import com.userservice.artis_backend.metier.article.service.ArticleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
@Slf4j
public class ArticleController {

    private final ArticleService service;

    @GetMapping
    public ResponseEntity<List<ArticleResponse>> findAll(
            @RequestParam(required = false) Long categorieId,
            @RequestParam(required = false) Long groupeId) {

        if (categorieId != null) {
            return ResponseEntity.ok(service.findByCategorie(categorieId));
        }
        if (groupeId != null) {
            return ResponseEntity.ok(service.findByGroupe(groupeId));
        }
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ArticleResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<ArticleResponse> create(@Valid @RequestBody ArticleRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ArticleResponse> update(@PathVariable Long id,
                                                  @Valid @RequestBody ArticleRequest req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
    @Value("${app.upload.dir}")
    private String uploadDir;

    @PostMapping("/upload-image")
    public ResponseEntity<?> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            java.io.File dir = new java.io.File(uploadDir);
            if (!dir.exists()) dir.mkdirs();

            String filename = java.util.UUID.randomUUID() + "_" + file.getOriginalFilename();
            java.nio.file.Path path = java.nio.file.Paths.get(uploadDir, filename);
            java.nio.file.Files.write(path, file.getBytes());

            String imageUrl = "http://localhost:8082/images/" + filename;
            log.info("[UPLOAD] Image saved → {}", path);
            return ResponseEntity.ok(java.util.Map.of("imageUrl", imageUrl));

        } catch (Exception e) {
            log.error("[UPLOAD] Error → {}", e.getMessage());
            return ResponseEntity.status(500).body(java.util.Map.of("error", e.getMessage()));
        }
    }

}