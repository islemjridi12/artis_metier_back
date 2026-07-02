package com.userservice.artis_backend.metier.article.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CategorieArticleResponse {
    private Long id;
    private String codeCategorie;
    private String libelle;

    // Infos du groupe associé (pour afficher dans le frontend)
    private Long groupeArticleId;
    private String groupeArticleLibelle;
    private String groupeArticleCode;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}