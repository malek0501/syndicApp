package com.blackwindow.syndic.dto;

import com.blackwindow.syndic.entities.EtatIncident;
import jakarta.validation.constraints.NotNull;

public class IncidentStatusUpdateDTO {

    @NotNull(message = "Le statut est obligatoire")
    private EtatIncident etat;

    // Constructors
    public IncidentStatusUpdateDTO() {}

    public IncidentStatusUpdateDTO(EtatIncident etat) {
        this.etat = etat;
    }

    // Getters and Setters
    public EtatIncident getEtat() {
        return etat;
    }

    public void setEtat(EtatIncident etat) {
        this.etat = etat;
    }
}