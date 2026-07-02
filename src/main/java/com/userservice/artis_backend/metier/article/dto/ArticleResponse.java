package com.userservice.artis_backend.metier.article.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class ArticleResponse {
    private Long id;
    private String codeArticle;
    private String libelle;
    private String description;
    private String codeBarre;
    private BigDecimal prixAchat;
    private BigDecimal prixVente;
    private BigDecimal tva;
    private String imageUrl;

    // Catégorie
    private Long categorieArticleId;
    private String categorieArticleLibelle;
    private String categorieArticleCode;

    // Groupe (via catégorie)
    private Long groupeArticleId;
    private String groupeArticleLibelle;

    // Unité
    private Long uniteId;
    private String uniteLibelle;
    private String uniteCode;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}