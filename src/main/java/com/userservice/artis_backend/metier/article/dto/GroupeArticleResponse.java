package com.userservice.artis_backend.metier.article.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class GroupeArticleResponse {
    private Long id;
    private String codeGroupeArticle;
    private String libelle;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}