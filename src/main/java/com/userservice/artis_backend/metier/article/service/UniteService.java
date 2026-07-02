package com.userservice.artis_backend.metier.article.service;

import com.userservice.artis_backend.metier.article.dto.UniteRequest;
import com.userservice.artis_backend.metier.article.dto.UniteResponse;
import com.userservice.artis_backend.metier.article.entity.Unite;
import com.userservice.artis_backend.metier.article.mapper.UniteMapper;
import com.userservice.artis_backend.metier.article.repository.UniteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UniteService {

    private final UniteRepository repository;

    public List<UniteResponse> findAll() {
        return repository.findAll().stream()
                .map(UniteMapper::toResponse)
                .toList();
    }

    public UniteResponse findById(Long id) {
        Unite entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Unité introuvable: " + id));
        return UniteMapper.toResponse(entity);
    }

    public UniteResponse create(UniteRequest req) {
        if (repository.existsByCodeUnite(req.getCodeUnite())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Code unité déjà utilisé: " + req.getCodeUnite());
        }
        Unite saved = repository.save(UniteMapper.toEntity(req));
        log.info("[UNITE] Created id={} code={}", saved.getId(), saved.getCodeUnite());
        return UniteMapper.toResponse(saved);
    }

    public UniteResponse update(Long id, UniteRequest req) {
        Unite entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Unité introuvable: " + id));

        if (!entity.getCodeUnite().equals(req.getCodeUnite())
                && repository.existsByCodeUnite(req.getCodeUnite())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Code unité déjà utilisé: " + req.getCodeUnite());
        }

        UniteMapper.updateEntity(entity, req);
        Unite saved = repository.save(entity);
        log.info("[UNITE] Updated id={}", id);
        return UniteMapper.toResponse(saved);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Unité introuvable: " + id);
        }
        repository.deleteById(id);
        log.info("[UNITE] Deleted id={}", id);
    }
}