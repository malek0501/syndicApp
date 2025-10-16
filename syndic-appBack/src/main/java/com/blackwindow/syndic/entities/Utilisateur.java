package com.blackwindow.syndic.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@MappedSuperclass
@Getter
@Setter
public abstract class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Column(name = "email", nullable = false)
    protected String email;

    @NotBlank(message = "Password is required")
    @Column(name = "mot_de_passe", nullable = false)
    protected String motDePasse;

    @NotBlank(message = "Last name is required")
    @Column(name = "nom", nullable = false)
    protected String nom;

    @NotBlank(message = "First name is required")
    @Column(name = "prenom", nullable = false)
    protected String prenom;

    public Utilisateur() {}

    public Utilisateur(String email, String motDePasse, String nom, String prenom) {
        this.email = email;
        this.motDePasse = motDePasse;
        this.nom = nom;
        this.prenom = prenom;
    }
}