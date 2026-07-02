package com.userservice.artis_backend.metier.client.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ClientRequest {

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 255)
    private String nom;

    @Size(max = 255)
    private String prenom;

    @Size(max = 50)
    private String telephone;

    @Email(message = "Email invalide")
    @Size(max = 255)
    private String email;

    private String adresse;
}