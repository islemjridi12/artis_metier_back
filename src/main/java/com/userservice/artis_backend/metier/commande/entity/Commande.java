package com.userservice.artis_backend.metier.commande.entity;

import com.userservice.artis_backend.metier.client.entity.Client;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "commande")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Commande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_commande")
    private Long id;

    @Column(name = "numero_commande", unique = true)
    private String numeroCommande;

    @Column(name = "date_commande")
    private LocalDate dateCommande;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "fk_client",
            referencedColumnName = "id_client",
            foreignKey = @ForeignKey(name = "fk_client_commande")
    )
    private Client client;

    @Column(name = "montant_total", precision = 15, scale = 3)
    private BigDecimal montantTotal;

    @OneToMany(mappedBy = "commande", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<LigneCommande> lignes = new ArrayList<>();

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}