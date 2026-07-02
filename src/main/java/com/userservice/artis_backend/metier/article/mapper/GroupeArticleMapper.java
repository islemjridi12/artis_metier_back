package com.userservice.artis_backend.metier.article.mapper;

import com.userservice.artis_backend.metier.article.dto.GroupeArticleRequest;
import com.userservice.artis_backend.metier.article.dto.GroupeArticleResponse;
import com.userservice.artis_backend.metier.article.entity.GroupeArticle;

import java.time.LocalDateTime;

public class GroupeArticleMapper {

    private GroupeArticleMapper() {}

    public static GroupeArticle toEntity(GroupeArticleRequest req) {
        return GroupeArticle.builder()
                .codeGroupeArticle(req.getCodeGroupeArticle())
                .libelle(req.getLibelle())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    public static void updateEntity(GroupeArticle entity, GroupeArticleRequest req) {
        entity.setCodeGroupeArticle(req.getCodeGroupeArticle());
        entity.setLibelle(req.getLibelle());
        entity.setUpdatedAt(LocalDateTime.now());
    }

    public static GroupeArticleResponse toResponse(GroupeArticle entity) {
        return GroupeArticleResponse.builder()
                .id(entity.getId())
                .codeGroupeArticle(entity.getCodeGroupeArticle())
                .libelle(entity.getLibelle())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}