package com.userservice.artis_backend.metier.article.controller;

import com.userservice.artis_backend.metier.article.dto.GroupeArticleRequest;
import com.userservice.artis_backend.metier.article.dto.GroupeArticleResponse;
import com.userservice.artis_backend.metier.article.service.GroupeArticleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groupes")
@RequiredArgsConstructor
public class GroupeArticleController {

    private final GroupeArticleService service;

    @GetMapping
    public ResponseEntity<List<GroupeArticleResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<GroupeArticleResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<GroupeArticleResponse> create(@Valid @RequestBody GroupeArticleRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GroupeArticleResponse> update(@PathVariable Long id,
                                                        @Valid @RequestBody GroupeArticleRequest req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
