package com.userservice.artis_backend.metier.article.entity;


import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "article_categorie")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategorieArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // au lieu de SEQUENCE
    @Column(name = "id_categorie_article")
    private Long id;

    private String codeCategorie;

    private String libelle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "fk_groupe_article",
            referencedColumnName = "id_groupe_article",
            foreignKey = @ForeignKey(name = "fk_groupe_article")
    )
    private GroupeArticle groupeArticle;


    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
