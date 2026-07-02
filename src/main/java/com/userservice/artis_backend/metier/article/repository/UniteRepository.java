package com.userservice.artis_backend.metier.article.repository;

import com.userservice.artis_backend.metier.article.entity.Unite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UniteRepository extends JpaRepository<Unite, Long> {
    Optional<Unite> findByCodeUnite(String code);
    boolean existsByCodeUnite(String code);
}