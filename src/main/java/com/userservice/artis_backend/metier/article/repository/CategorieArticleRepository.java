package com.userservice.artis_backend.metier.article.repository;

import com.userservice.artis_backend.metier.article.entity.CategorieArticle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategorieArticleRepository extends JpaRepository<CategorieArticle, Long> {

    List<CategorieArticle> findByGroupeArticleId(Long groupeId);

    boolean existsByCodeCategorie(String code);
}