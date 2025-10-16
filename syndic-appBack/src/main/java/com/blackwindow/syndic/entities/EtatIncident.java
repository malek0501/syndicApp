package com.blackwindow.syndic.entities;

public enum EtatIncident {
    EN_ATTENTE("En attente"),
    EN_COURS("En cours"),
    RESOLU("Résolu");

    private final String displayName;

    EtatIncident(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}