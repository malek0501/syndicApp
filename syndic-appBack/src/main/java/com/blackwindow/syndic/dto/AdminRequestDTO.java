// src/main/java/com/blackwindow/syndic/dto/AdminRequestDTO.java
package com.blackwindow.syndic.dto;

public class AdminRequestDTO {
    private String prenom;
    private String nom;
    private String email;
    private String motDePasse;
    private String telephone;

    // Getters and setters
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
}