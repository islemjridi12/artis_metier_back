package com.userservice.artis_backend.metier.article.service;

import com.userservice.artis_backend.metier.article.dto.ArticleRequest;
import com.userservice.artis_backend.metier.article.dto.ArticleResponse;
import com.userservice.artis_backend.metier.article.entity.Article;
import com.userservice.artis_backend.metier.article.entity.CategorieArticle;
import com.userservice.artis_backend.metier.article.entity.Unite;
import com.userservice.artis_backend.metier.article.mapper.ArticleMapper;
import com.userservice.artis_backend.metier.article.repository.ArticleRepository;
import com.userservice.artis_backend.metier.article.repository.CategorieArticleRepository;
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
public class ArticleService {

    private final ArticleRepository repository;
    private final CategorieArticleRepository categorieRepository;
    private final UniteRepository uniteRepository;

    public List<ArticleResponse> findAll() {
        return repository.findAll().stream()
                .map(ArticleMapper::toResponse)
                .toList();
    }

    public List<ArticleResponse> findByCategorie(Long categorieId) {
        return repository.findByCategorieArticleId(categorieId).stream()
                .map(ArticleMapper::toResponse)
                .toList();
    }

    public List<ArticleResponse> findByGroupe(Long groupeId) {
        return repository.findByCategorieArticleGroupeArticleId(groupeId).stream()
                .map(ArticleMapper::toResponse)
                .toList();
    }

    public ArticleResponse findById(Long id) {
        Article entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Article introuvable: " + id));
        return ArticleMapper.toResponse(entity);
    }

    public ArticleResponse create(ArticleRequest req) {
        if (repository.existsByCodeArticle(req.getCodeArticle())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Code article déjà utilisé: " + req.getCodeArticle());
        }

        CategorieArticle categorie = categorieRepository.findById(req.getCategorieArticleId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Catégorie introuvable: " + req.getCategorieArticleId()));

        Unite unite = uniteRepository.findById(req.getUniteId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Unité introuvable: " + req.getUniteId()));

        Article saved = repository.save(ArticleMapper.toEntity(req, categorie, unite));
        log.info("[ARTICLE] Created id={} code={}", saved.getId(), saved.getCodeArticle());
        return ArticleMapper.toResponse(saved);
    }

    public ArticleResponse update(Long id, ArticleRequest req) {
        Article entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Article introuvable: " + id));

        if (!entity.getCodeArticle().equals(req.getCodeArticle())
                && repository.existsByCodeArticle(req.getCodeArticle())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Code article déjà utilisé: " + req.getCodeArticle());
        }

        CategorieArticle categorie = categorieRepository.findById(req.getCategorieArticleId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Catégorie introuvable: " + req.getCategorieArticleId()));

        Unite unite = uniteRepository.findById(req.getUniteId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Unité introuvable: " + req.getUniteId()));

        ArticleMapper.updateEntity(entity, req, categorie, unite);
        Article saved = repository.save(entity);
        log.info("[ARTICLE] Updated id={}", id);
        return ArticleMapper.toResponse(saved);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Article introuvable: " + id);
        }
        repository.deleteById(id);
        log.info("[ARTICLE] Deleted id={}", id);
    }
}