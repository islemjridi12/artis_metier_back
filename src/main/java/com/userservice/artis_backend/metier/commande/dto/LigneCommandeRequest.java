package com.userservice.artis_backend.metier.commande.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class LigneCommandeRequest {

    @NotNull(message = "L'article est obligatoire")
    private Long articleId;

    @NotNull(message = "La quantité est obligatoire")
    @Positive
    private BigDecimal quantite;

    @NotNull(message = "Le prix unitaire est obligatoire")
    @Positive
    private BigDecimal prixUnitaire;
}