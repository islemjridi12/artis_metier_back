package com.userservice.artis_backend.metier.article.controller;

import com.userservice.artis_backend.metier.article.dto.CategorieArticleRequest;
import com.userservice.artis_backend.metier.article.dto.CategorieArticleResponse;
import com.userservice.artis_backend.metier.article.service.CategorieArticleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategorieArticleController {

    private final CategorieArticleService service;

    @GetMapping
    public ResponseEntity<List<CategorieArticleResponse>> findAll(
            @RequestParam(required = false) Long groupeId) {

        if (groupeId != null) {
            return ResponseEntity.ok(service.findByGroupe(groupeId));
        }
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategorieArticleResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<CategorieArticleResponse> create(@Valid @RequestBody CategorieArticleRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategorieArticleResponse> update(@PathVariable Long id,
                                                           @Valid @RequestBody CategorieArticleRequest req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}