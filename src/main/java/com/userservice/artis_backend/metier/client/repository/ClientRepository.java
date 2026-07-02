package com.userservice.artis_backend.metier.client.repository;

import com.userservice.artis_backend.metier.client.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {
    boolean existsByEmail(String email);
    List<Client> findByNomContainingIgnoreCase(String nom);
}