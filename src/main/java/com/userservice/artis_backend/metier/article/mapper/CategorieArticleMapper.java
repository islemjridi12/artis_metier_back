package com.userservice.artis_backend.metier.article.mapper;

import com.userservice.artis_backend.metier.article.dto.CategorieArticleRequest;
import com.userservice.artis_backend.metier.article.dto.CategorieArticleResponse;
import com.userservice.artis_backend.metier.article.entity.CategorieArticle;
import com.userservice.artis_backend.metier.article.entity.GroupeArticle;

import java.time.LocalDateTime;

public class CategorieArticleMapper {

    private CategorieArticleMapper() {}

    public static CategorieArticle toEntity(CategorieArticleRequest req, GroupeArticle groupe) {
        return CategorieArticle.builder()
                .codeCategorie(req.getCodeCategorie())
                .libelle(req.getLibelle())
                .groupeArticle(groupe)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    public static void updateEntity(CategorieArticle entity,
                                    CategorieArticleRequest req,
                                    GroupeArticle groupe) {
        entity.setCodeCategorie(req.getCodeCategorie());
        entity.setLibelle(req.getLibelle());
        entity.setGroupeArticle(groupe);
        entity.setUpdatedAt(LocalDateTime.now());
    }

    public static CategorieArticleResponse toResponse(CategorieArticle entity) {
        GroupeArticle g = entity.getGroupeArticle();
        return CategorieArticleResponse.builder()
                .id(entity.getId())
                .codeCategorie(entity.getCodeCategorie())
                .libelle(entity.getLibelle())
                .groupeArticleId(g != null ? g.getId() : null)
                .groupeArticleLibelle(g != null ? g.getLibelle() : null)
                .groupeArticleCode(g != null ? g.getCodeGroupeArticle() : null)
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}