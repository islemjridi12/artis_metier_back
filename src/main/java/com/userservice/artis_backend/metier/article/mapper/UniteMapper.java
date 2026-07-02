package com.userservice.artis_backend.metier.article.mapper;

import com.userservice.artis_backend.metier.article.dto.UniteRequest;
import com.userservice.artis_backend.metier.article.dto.UniteResponse;
import com.userservice.artis_backend.metier.article.entity.Unite;
import java.time.LocalDateTime;

public class UniteMapper {

    private UniteMapper() {}

    public static Unite toEntity(UniteRequest req) {
        return Unite.builder()
                .codeUnite(req.getCodeUnite())
                .libelle(req.getLibelle())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    public static void updateEntity(Unite entity, UniteRequest req) {
        entity.setCodeUnite(req.getCodeUnite());
        entity.setLibelle(req.getLibelle());
        entity.setUpdatedAt(LocalDateTime.now());
    }

    public static UniteResponse toResponse(Unite entity) {
        return UniteResponse.builder()
                .id(entity.getId())
                .codeUnite(entity.getCodeUnite())
                .libelle(entity.getLibelle())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}