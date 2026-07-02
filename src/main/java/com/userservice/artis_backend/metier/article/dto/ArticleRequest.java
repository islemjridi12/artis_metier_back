package com.userservice.artis_backend.metier.article.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ArticleRequest {

    @NotBlank(message = "Le code article est obligatoire")
    @Size(max = 255)
    private String codeArticle;

    @NotBlank(message = "Le libellé est obligatoire")
    @Size(max = 255)
    private String libelle;

    private String description;

    private String codeBarre;

    @NotNull(message = "Le prix d'achat est obligatoire")
    @PositiveOrZero
    private BigDecimal prixAchat;

    @NotNull(message = "Le prix de vente est obligatoire")
    @PositiveOrZero
    private BigDecimal prixVente;

    @DecimalMin(value = "0.0") @DecimalMax(value = "100.0")
    private BigDecimal tva;

    private String imageUrl;

    @NotNull(message = "La catégorie est obligatoire")
    private Long categorieArticleId;

    @NotNull(message = "L'unité est obligatoire")
    private Long uniteId;
}