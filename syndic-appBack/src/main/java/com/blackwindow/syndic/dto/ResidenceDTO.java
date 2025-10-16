package com.blackwindow.syndic.dto;

import lombok.Data;

@Data
public class ResidenceDTO {
    private Long idResidence;
    private String nom;
    private String adresse;
    private String ville;
    private Integer nbAppartements;
    private SyndicResponseDTO syndic; // ou juste syndicId si tu veux alléger
}
