package com.userservice.artis_backend.metier.article.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class GroupeArticleRequest {

    @NotBlank(message = "Le code est obligatoire")
    @Size(max = 255)
    private String codeGroupeArticle;

    @NotBlank(message = "Le libellé est obligatoire")
    @Size(max = 255)
    private String libelle;

}
