package com.blackwindow.syndic.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResidentRequestDTO {
    @NotBlank(message = "Nom est requis")
    private String nom;

    @NotBlank(message = "Prénom est requis")
    private String prenom;

    @NotBlank(message = "Email est requis")
    private String email;

    @NotBlank(message = "Mot de passe est requis")
    private String motDePasse;

    @NotBlank(message = "Appartement est requis")
    private String appartement;

    @NotBlank(message = "Téléphone est requis")
    private String telephone;

    // Nouveau champ pour le nom de la résidence
    private String residenceName;
}