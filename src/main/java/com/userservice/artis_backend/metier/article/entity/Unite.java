package com.userservice.artis_backend.metier.article.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "article_unite")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Unite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_unite")
    private Long id;

    @Column(name = "code_unite", unique = true)
    private String codeUnite;

    @Column(name = "libelle")
    private String libelle;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}