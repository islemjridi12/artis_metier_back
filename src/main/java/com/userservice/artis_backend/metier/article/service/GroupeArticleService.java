package com.userservice.artis_backend.metier.article.service;

import com.userservice.artis_backend.metier.article.dto.GroupeArticleRequest;
import com.userservice.artis_backend.metier.article.dto.GroupeArticleResponse;
import com.userservice.artis_backend.metier.article.entity.GroupeArticle;
import com.userservice.artis_backend.metier.article.mapper.GroupeArticleMapper;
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
public class GroupeArticleService {

    private final GroupeArticleRepository repository;

    public List<GroupeArticleResponse> findAll() {
        return repository.findAll().stream()
                .map(GroupeArticleMapper::toResponse)
                .toList();
    }

    public GroupeArticleResponse findById(Long id) {
        GroupeArticle entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Groupe article introuvable: " + id));
        return GroupeArticleMapper.toResponse(entity);
    }

    public GroupeArticleResponse create(GroupeArticleRequest req) {

        if (repository.existsByCodeGroupeArticle(req.getCodeGroupeArticle())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Code groupe déjà utilisé: " + req.getCodeGroupeArticle()
            );
        }

        GroupeArticle entity = GroupeArticleMapper.toEntity(req);
        GroupeArticle saved = repository.save(entity);

        log.info("[GROUPE] Created id={} code={}", saved.getId(), saved.getCodeGroupeArticle());

        return GroupeArticleMapper.toResponse(saved);
    }

    public GroupeArticleResponse update(Long id, GroupeArticleRequest req) {

        GroupeArticle entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Groupe article introuvable: " + id));

        // Vérifier unicité du code si changé
        if (!entity.getCodeGroupeArticle().equals(req.getCodeGroupeArticle())
                && repository.existsByCodeGroupeArticle(req.getCodeGroupeArticle())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Code groupe déjà utilisé: " + req.getCodeGroupeArticle()
            );
        }

        GroupeArticleMapper.updateEntity(entity, req);
        GroupeArticle saved = repository.save(entity);

        log.info("[GROUPE] Updated id={}", id);

        return GroupeArticleMapper.toResponse(saved);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Groupe article introuvable: " + id);
        }
        repository.deleteById(id);
        log.info("[GROUPE] Deleted id={}", id);
    }
}