package com.userservice.artis_backend.metier.article.repository;

import com.userservice.artis_backend.metier.article.entity.GroupeArticle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GroupeArticleRepository extends JpaRepository<GroupeArticle, Long> {
    Optional<GroupeArticle> findByCodeGroupeArticle(String code);
    boolean existsByCodeGroupeArticle(String code);
}