package com.userservice.artis_backend.metier.client.service;

import com.userservice.artis_backend.metier.client.dto.ClientRequest;
import com.userservice.artis_backend.metier.client.dto.ClientResponse;
import com.userservice.artis_backend.metier.client.entity.Client;
import com.userservice.artis_backend.metier.client.mapper.ClientMapper;
import com.userservice.artis_backend.metier.client.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ClientService {

    private final ClientRepository repository;

    public List<ClientResponse> findAll() {
        return repository.findAll().stream()
                .map(ClientMapper::toResponse)
                .toList();
    }

    public List<ClientResponse> search(String nom) {
        return repository.findByNomContainingIgnoreCase(nom).stream()
                .map(ClientMapper::toResponse)
                .toList();
    }

    public ClientResponse findById(Long id) {
        Client entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Client introuvable: " + id));
        return ClientMapper.toResponse(entity);
    }

    public ClientResponse create(ClientRequest req) {
        if (req.getEmail() != null && !req.getEmail().isBlank()
                && repository.existsByEmail(req.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email déjà utilisé: " + req.getEmail());
        }
        Client saved = repository.save(ClientMapper.toEntity(req));
        log.info("[CLIENT] Created id={} nom={}", saved.getId(), saved.getNom());
        return ClientMapper.toResponse(saved);
    }

    public ClientResponse update(Long id, ClientRequest req) {
        Client entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Client introuvable: " + id));

        if (req.getEmail() != null && !req.getEmail().isBlank()
                && !req.getEmail().equals(entity.getEmail())
                && repository.existsByEmail(req.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email déjà utilisé: " + req.getEmail());
        }

        ClientMapper.updateEntity(entity, req);
        Client saved = repository.save(entity);
        log.info("[CLIENT] Updated id={}", id);
        return ClientMapper.toResponse(saved);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Client introuvable: " + id);
        }
        repository.deleteById(id);
        log.info("[CLIENT] Deleted id={}", id);
    }
}