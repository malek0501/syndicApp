package com.blackwindow.syndic.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
public class SyndicDetailDTO {
    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String role;
    private LocalDateTime dateCreation;
    private LocalDateTime derniereConnexion;
    private List<ResidenceSimpleDTO> residences;
    private Integer totalResidences;
    private Integer totalAppartements;
    
    @Data
    public static class ResidenceSimpleDTO {
        private Long idResidence;
        private String nom;
        private String adresse;
        private String ville;
        private Integer nbAppartements;
    }
}