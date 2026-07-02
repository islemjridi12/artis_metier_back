package com.userservice.artis_backend.metier.commande.repository;

import com.userservice.artis_backend.metier.commande.entity.Commande;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// CommandeRepository.java
@Repository
public interface CommandeRepository extends JpaRepository<Commande, Long> {

    @EntityGraph(attributePaths = {"lignes", "lignes.article", "client"})
    List<Commande> findAll();

    @EntityGraph(attributePaths = {"lignes", "lignes.article", "client"})
    List<Commande> findByClientId(Long clientId);

    boolean existsByNumeroCommande(String numero);
}