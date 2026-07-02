package com.userservice.artis_backend.metier.article.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "article")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_article")
    private Long id;

    @Column(name = "code_article", unique = true)
    private String codeArticle;

    @Column(name = "libelle")
    private String libelle;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "code_barre")
    private String codeBarre;

    @Column(name = "prix_achat", precision = 15, scale = 3)
    private BigDecimal prixAchat;

    @Column(name = "prix_vente", precision = 15, scale = 3)
    private BigDecimal prixVente;

    @Column(name = "tva", precision = 5, scale = 2)
    private BigDecimal tva;

    @Column(name = "image_url")
    private String imageUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "fk_categorie_article",
            referencedColumnName = "id_categorie_article",
            foreignKey = @ForeignKey(name = "fk_categorie_article")
    )
    private CategorieArticle categorieArticle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "fk_unite",
            referencedColumnName = "id_unite",
            foreignKey = @ForeignKey(name = "fk_unite")
    )
    private Unite unite;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
