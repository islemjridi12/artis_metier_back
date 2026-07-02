package com.userservice.artis_backend.metier.article.repository;

import com.userservice.artis_backend.metier.article.entity.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {
    boolean existsByCodeArticle(String code);
    List<Article> findByCategorieArticleId(Long categorieId);
    List<Article> findByCategorieArticleGroupeArticleId(Long groupeId);
}