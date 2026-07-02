package com.userservice.artis_backend.metier.article.service;

import com.userservice.artis_backend.metier.article.dto.CategorieArticleRequest;
import com.userservice.artis_backend.metier.article.dto.CategorieArticleResponse;
import com.userservice.artis_backend.metier.article.entity.CategorieArticle;
import com.userservice.artis_backend.metier.article.entity.GroupeArticle;
import com.userservice.artis_backend.metier.article.mapper.CategorieArticleMapper;
import com.userservice.artis_backend.metier.article.repository.CategorieArticleRepository;
import com.userservice.artis_backend.metier.article.repository.GroupeArticleRepository;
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
public class CategorieArticleService {

    private final CategorieArticleRepository repository;
    private final GroupeArticleRepository groupeRepository;

    public List<CategorieArticleResponse> findAll() {
        return repository.findAll().stream()
                .map(CategorieArticleMapper::toResponse)
                .toList();
    }

    public List<CategorieArticleResponse> findByGroupe(Long groupeId) {
        return repository.findByGroupeArticleId(groupeId).stream()
                .map(CategorieArticleMapper::toResponse)
                .toList();
    }

    public CategorieArticleResponse findById(Long id) {
        CategorieArticle entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Catégorie introuvable: " + id));
        return CategorieArticleMapper.toResponse(entity);
    }

    public CategorieArticleResponse create(CategorieArticleRequest req) {

        if (repository.existsByCodeCategorie(req.getCodeCategorie())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Code catégorie déjà utilisé: " + req.getCodeCategorie()
            );
        }

        GroupeArticle groupe = groupeRepository.findById(req.getGroupeArticleId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Groupe article introuvable: " + req.getGroupeArticleId()
                ));

        CategorieArticle entity = CategorieArticleMapper.toEntity(req, groupe);
        CategorieArticle saved = repository.save(entity);

        log.info("[CATEGORIE] Created id={} code={}", saved.getId(), saved.getCodeCategorie());

        return CategorieArticleMapper.toResponse(saved);
    }

    public CategorieArticleResponse update(Long id, CategorieArticleRequest req) {

        CategorieArticle entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Catégorie introuvable: " + id));

        // Vérifier unicité si code changé
        if (!entity.getCodeCategorie().equals(req.getCodeCategorie())
                && repository.existsByCodeCategorie(req.getCodeCategorie())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Code catégorie déjà utilisé: " + req.getCodeCategorie()
            );
        }

        GroupeArticle groupe = groupeRepository.findById(req.getGroupeArticleId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Groupe article introuvable: " + req.getGroupeArticleId()
                ));

        CategorieArticleMapper.updateEntity(entity, req, groupe);
        CategorieArticle saved = repository.save(entity);

        log.info("[CATEGORIE] Updated id={}", id);

        return CategorieArticleMapper.toResponse(saved);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Catégorie introuvable: " + id);
        }
        repository.deleteById(id);
        log.info("[CATEGORIE] Deleted id={}", id);
    }
}