package com.blackwindow.syndic.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.ToString;

@ToString
@Data
public class SyndicRequestDTO {

    private Long id;


    @NotBlank(message = "Nom est obligatoire")
    private String nom;

    @NotBlank(message = "Prénom est obligatoire")
    private String prenom;

    @Email(message = "Email doit être valide")
    @NotBlank(message = "Email est obligatoire")
    private String email;

    @NotBlank(message = "Mot de passe est obligatoire")
    private String motDePasse;

    @NotBlank(message = "Téléphone est obligatoire")
    private String telephone;



}

