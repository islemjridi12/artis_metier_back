package com.userservice.artis_backend.metier.commande.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class CommandeResponse {
    private Long id;
    private String numeroCommande;
    private LocalDate dateCommande;

    // Client
    private Long clientId;
    private String clientNom;
    private String clientPrenom;
    private String clientTelephone;

    private BigDecimal montantTotal;
    private List<LigneCommandeResponse> lignes;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}