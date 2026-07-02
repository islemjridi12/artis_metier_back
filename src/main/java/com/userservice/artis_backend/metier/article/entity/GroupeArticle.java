package com.userservice.artis_backend.metier.article.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "article_groupe")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupeArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_groupe_article")
    private Long id;

    @Column(unique = true)
    private String codeGroupeArticle;

    private String libelle;


    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}