package com.userservice.artis_backend.metier.commande.entity;

import com.userservice.artis_backend.metier.article.entity.Article;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ligne_commande")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LigneCommande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ligne_commande")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "fk_commande",
            referencedColumnName = "id_commande",
            foreignKey = @ForeignKey(name = "fk_commande_ligne")
    )
    private Commande commande;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "fk_article",
            referencedColumnName = "id_article",
            foreignKey = @ForeignKey(name = "fk_article_ligne")
    )
    private Article article;

    @Column(name = "quantite", precision = 15, scale = 3)
    private BigDecimal quantite;

    @Column(name = "prix_unitaire", precision = 15, scale = 3)
    private BigDecimal prixUnitaire;

    @Column(name = "montant_ligne", precision = 15, scale = 3)
    private BigDecimal montantLigne;
}