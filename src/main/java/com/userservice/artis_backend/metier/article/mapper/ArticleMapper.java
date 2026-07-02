package com.userservice.artis_backend.metier.article.mapper;

import com.userservice.artis_backend.metier.article.dto.ArticleRequest;
import com.userservice.artis_backend.metier.article.dto.ArticleResponse;
import com.userservice.artis_backend.metier.article.entity.Article;
import com.userservice.artis_backend.metier.article.entity.CategorieArticle;
import com.userservice.artis_backend.metier.article.entity.GroupeArticle;
import com.userservice.artis_backend.metier.article.entity.Unite;
import java.time.LocalDateTime;

public class ArticleMapper {

    private ArticleMapper() {}

    public static Article toEntity(ArticleRequest req, CategorieArticle categorie, Unite unite) {
        return Article.builder()
                .codeArticle(req.getCodeArticle())
                .libelle(req.getLibelle())
                .description(req.getDescription())
                .codeBarre(req.getCodeBarre())
                .prixAchat(req.getPrixAchat())
                .prixVente(req.getPrixVente())
                .tva(req.getTva())
                .imageUrl(req.getImageUrl())
                .categorieArticle(categorie)
                .unite(unite)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    public static void updateEntity(Article entity, ArticleRequest req,
                                    CategorieArticle categorie, Unite unite) {
        entity.setCodeArticle(req.getCodeArticle());
        entity.setLibelle(req.getLibelle());
        entity.setDescription(req.getDescription());
        entity.setCodeBarre(req.getCodeBarre());
        entity.setPrixAchat(req.getPrixAchat());
        entity.setPrixVente(req.getPrixVente());
        entity.setTva(req.getTva());
        entity.setImageUrl(req.getImageUrl());
        entity.setCategorieArticle(categorie);
        entity.setUnite(unite);
        entity.setUpdatedAt(LocalDateTime.now());
    }

    public static ArticleResponse toResponse(Article entity) {
        CategorieArticle cat = entity.getCategorieArticle();
        GroupeArticle grp = cat != null ? cat.getGroupeArticle() : null;
        Unite u = entity.getUnite();

        return ArticleResponse.builder()
                .id(entity.getId())
                .codeArticle(entity.getCodeArticle())
                .libelle(entity.getLibelle())
                .description(entity.getDescription())
                .codeBarre(entity.getCodeBarre())
                .prixAchat(entity.getPrixAchat())
                .prixVente(entity.getPrixVente())
                .tva(entity.getTva())
                .imageUrl(entity.getImageUrl())
                .categorieArticleId(cat != null ? cat.getId() : null)
                .categorieArticleLibelle(cat != null ? cat.getLibelle() : null)
                .categorieArticleCode(cat != null ? cat.getCodeCategorie() : null)
                .groupeArticleId(grp != null ? grp.getId() : null)
                .groupeArticleLibelle(grp != null ? grp.getLibelle() : null)
                .uniteId(u != null ? u.getId() : null)
                .uniteLibelle(u != null ? u.getLibelle() : null)
                .uniteCode(u != null ? u.getCodeUnite() : null)
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}