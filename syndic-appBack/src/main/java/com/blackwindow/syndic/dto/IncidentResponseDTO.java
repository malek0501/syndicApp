package com.blackwindow.syndic.dto;

import com.blackwindow.syndic.entities.EtatIncident;

public class IncidentResponseDTO {

    private Long idIncident;
    private String titre;
    private String description;
    private EtatIncident etat;
    private String dateSignalement;
    private String photoUrl;
    private Long residentId;
    private String residentNom;
    private String residentPrenom;
    private String residentEmail;
    private String residentAppartement;
    private Long residenceId;
    private String residenceNom;

    // Constructors
    public IncidentResponseDTO() {}

    // Getters and Setters
    public Long getIdIncident() {
        return idIncident;
    }

    public void setIdIncident(Long idIncident) {
        this.idIncident = idIncident;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public EtatIncident getEtat() {
        return etat;
    }

    public void setEtat(EtatIncident etat) {
        this.etat = etat;
    }

    public String getDateSignalement() {
        return dateSignalement;
    }

    public void setDateSignalement(String dateSignalement) {
        this.dateSignalement = dateSignalement;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public Long getResidentId() {
        return residentId;
    }

    public void setResidentId(Long residentId) {
        this.residentId = residentId;
    }

    public String getResidentNom() {
        return residentNom;
    }

    public void setResidentNom(String residentNom) {
        this.residentNom = residentNom;
    }

    public String getResidentPrenom() {
        return residentPrenom;
    }

    public void setResidentPrenom(String residentPrenom) {
        this.residentPrenom = residentPrenom;
    }

    public String getResidentEmail() {
        return residentEmail;
    }

    public void setResidentEmail(String residentEmail) {
        this.residentEmail = residentEmail;
    }

    public String getResidentAppartement() {
        return residentAppartement;
    }

    public void setResidentAppartement(String residentAppartement) {
        this.residentAppartement = residentAppartement;
    }

    public Long getResidenceId() {
        return residenceId;
    }

    public void setResidenceId(Long residenceId) {
        this.residenceId = residenceId;
    }

    public String getResidenceNom() {
        return residenceNom;
    }

    public void setResidenceNom(String residenceNom) {
        this.residenceNom = residenceNom;
    }
}