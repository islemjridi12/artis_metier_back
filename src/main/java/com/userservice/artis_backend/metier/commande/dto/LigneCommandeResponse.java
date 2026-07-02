package com.userservice.artis_backend.metier.commande.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class LigneCommandeResponse {
    private Long id;
    private Long articleId;
    private String articleCode;
    private String articleLibelle;
    private BigDecimal quantite;
    private BigDecimal prixUnitaire;
    private BigDecimal montantLigne;
}