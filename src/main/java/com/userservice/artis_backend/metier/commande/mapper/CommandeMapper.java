package com.userservice.artis_backend.metier.commande.mapper;

import com.userservice.artis_backend.metier.article.entity.Article;
import com.userservice.artis_backend.metier.client.entity.Client;
import com.userservice.artis_backend.metier.commande.dto.*;
import com.userservice.artis_backend.metier.commande.entity.Commande;
import com.userservice.artis_backend.metier.commande.entity.LigneCommande;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class CommandeMapper {

    private CommandeMapper() {}

    public static LigneCommande toLigneEntity(LigneCommandeRequest req, Article article) {
        BigDecimal montant = req.getPrixUnitaire().multiply(req.getQuantite());
        return LigneCommande.builder()
                .article(article)
                .quantite(req.getQuantite())
                .prixUnitaire(req.getPrixUnitaire())
                .montantLigne(montant)
                .build();
    }

    public static LigneCommandeResponse toLigneResponse(LigneCommande entity) {
        Article a = entity.getArticle();
        return LigneCommandeResponse.builder()
                .id(entity.getId())
                .articleId(a != null ? a.getId() : null)
                .articleCode(a != null ? a.getCodeArticle() : null)
                .articleLibelle(a != null ? a.getLibelle() : null)
                .quantite(entity.getQuantite())
                .prixUnitaire(entity.getPrixUnitaire())
                .montantLigne(entity.getMontantLigne())
                .build();
    }

    public static CommandeResponse toResponse(Commande entity) {
        Client c = entity.getClient();
        List<LigneCommandeResponse> lignes = entity.getLignes().stream()
                .map(CommandeMapper::toLigneResponse)
                .toList();

        return CommandeResponse.builder()
                .id(entity.getId())
                .numeroCommande(entity.getNumeroCommande())
                .dateCommande(entity.getDateCommande())
                .clientId(c != null ? c.getId() : null)
                .clientNom(c != null ? c.getNom() : null)
                .clientPrenom(c != null ? c.getPrenom() : null)
                .clientTelephone(c != null ? c.getTelephone() : null)
                .montantTotal(entity.getMontantTotal())
                .lignes(lignes)
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}