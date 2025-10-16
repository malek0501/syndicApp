package com.blackwindow.syndic.dto;

public class AuthRequest {
    private String email;
    private String motDePasse;

    // Getters et Setters
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    @Override
    public String toString() {
        return "AuthRequest{email='" + email + "', motDePasse='[PROTECTED]'}";
    }
}