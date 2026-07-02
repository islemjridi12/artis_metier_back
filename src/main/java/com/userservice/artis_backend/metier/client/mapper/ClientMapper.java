package com.userservice.artis_backend.metier.client.mapper;

import com.userservice.artis_backend.metier.client.dto.ClientRequest;
import com.userservice.artis_backend.metier.client.dto.ClientResponse;
import com.userservice.artis_backend.metier.client.entity.Client;
import java.time.LocalDateTime;

public class ClientMapper {

    private ClientMapper() {}

    public static Client toEntity(ClientRequest req) {
        return Client.builder()
                .nom(req.getNom())
                .prenom(req.getPrenom())
                .telephone(req.getTelephone())
                .email(req.getEmail())
                .adresse(req.getAdresse())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    public static void updateEntity(Client entity, ClientRequest req) {
        entity.setNom(req.getNom());
        entity.setPrenom(req.getPrenom());
        entity.setTelephone(req.getTelephone());
        entity.setEmail(req.getEmail());
        entity.setAdresse(req.getAdresse());
        entity.setUpdatedAt(LocalDateTime.now());
    }

    public static ClientResponse toResponse(Client entity) {
        return ClientResponse.builder()
                .id(entity.getId())
                .nom(entity.getNom())
                .prenom(entity.getPrenom())
                .telephone(entity.getTelephone())
                .email(entity.getEmail())
                .adresse(entity.getAdresse())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}