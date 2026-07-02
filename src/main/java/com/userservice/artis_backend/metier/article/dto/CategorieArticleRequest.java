package com.userservice.artis_backend.metier.article.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategorieArticleRequest {

    @NotBlank(message = "Le code est obligatoire")
    @Size(max = 255)
    private String codeCategorie;

    @NotBlank(message = "Le libellé est obligatoire")
    @Size(max = 255)
    private String libelle;

    @NotNull(message = "Le groupe d'article est obligatoire")
    private Long groupeArticleId;

}