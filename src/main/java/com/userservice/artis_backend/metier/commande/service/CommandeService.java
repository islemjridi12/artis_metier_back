package com.userservice.artis_backend.metier.commande.service;

import com.userservice.artis_backend.metier.article.entity.Article;
import com.userservice.artis_backend.metier.article.repository.ArticleRepository;
import com.userservice.artis_backend.metier.client.entity.Client;
import com.userservice.artis_backend.metier.client.repository.ClientRepository;
import com.userservice.artis_backend.metier.commande.dto.*;
import com.userservice.artis_backend.metier.commande.entity.Commande;
import com.userservice.artis_backend.metier.commande.entity.LigneCommande;
import com.userservice.artis_backend.metier.commande.mapper.CommandeMapper;
import com.userservice.artis_backend.metier.commande.repository.CommandeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CommandeService {

    private final CommandeRepository repository;
    private final ClientRepository clientRepository;
    private final ArticleRepository articleRepository;

    public List<CommandeResponse> findAll() {
        return repository.findAll().stream()
                .map(CommandeMapper::toResponse)
                .toList();
    }

    public List<CommandeResponse> findByClient(Long clientId) {
        return repository.findByClientId(clientId).stream()
                .map(CommandeMapper::toResponse)
                .toList();
    }

    public CommandeResponse findById(Long id) {
        Commande entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Commande introuvable: " + id));
        return CommandeMapper.toResponse(entity);
    }

    public CommandeResponse create(CommandeRequest req) {
        Client client = clientRepository.findById(req.getClientId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Client introuvable: " + req.getClientId()));

        // Générer numéro commande automatique : CMD-YYYYMMDD-XXXXX
        String numero = genererNumero();

        Commande commande = Commande.builder()
                .numeroCommande(numero)
                .dateCommande(req.getDateCommande())
                .client(client)
                .montantTotal(BigDecimal.ZERO)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Construire les lignes
        BigDecimal total = BigDecimal.ZERO;
        for (LigneCommandeRequest ligneReq : req.getLignes()) {
            Article article = articleRepository.findById(ligneReq.getArticleId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Article introuvable: " + ligneReq.getArticleId()));

            LigneCommande ligne = CommandeMapper.toLigneEntity(ligneReq, article);
            ligne.setCommande(commande);
            commande.getLignes().add(ligne);
            total = total.add(ligne.getMontantLigne());
        }

        commande.setMontantTotal(total);
        Commande saved = repository.save(commande);
        log.info("[COMMANDE] Created id={} numero={} total={}", saved.getId(), saved.getNumeroCommande(), saved.getMontantTotal());
        return CommandeMapper.toResponse(saved);
    }

    public CommandeResponse update(Long id, CommandeRequest req) {
        Commande commande = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Commande introuvable: " + id));

        Client client = clientRepository.findById(req.getClientId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Client introuvable: " + req.getClientId()));

        commande.setClient(client);
        commande.setDateCommande(req.getDateCommande());
        commande.getLignes().clear();

        BigDecimal total = BigDecimal.ZERO;
        for (LigneCommandeRequest ligneReq : req.getLignes()) {
            Article article = articleRepository.findById(ligneReq.getArticleId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Article introuvable: " + ligneReq.getArticleId()));

            LigneCommande ligne = CommandeMapper.toLigneEntity(ligneReq, article);
            ligne.setCommande(commande);
            commande.getLignes().add(ligne);
            total = total.add(ligne.getMontantLigne());
        }

        commande.setMontantTotal(total);
        commande.setUpdatedAt(LocalDateTime.now());
        Commande saved = repository.save(commande);
        log.info("[COMMANDE] Updated id={}", id);
        return CommandeMapper.toResponse(saved);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Commande introuvable: " + id);
        }
        repository.deleteById(id);
        log.info("[COMMANDE] Deleted id={}", id);
    }

    private String genererNumero() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String random = String.format("%05d", (long)(Math.random() * 99999));
        String numero = "CMD-" + date + "-" + random;
        // Sécurité anti-collision
        while (repository.existsByNumeroCommande(numero)) {
            random = String.format("%05d", (long)(Math.random() * 99999));
            numero = "CMD-" + date + "-" + random;
        }
        return numero;
    }
}