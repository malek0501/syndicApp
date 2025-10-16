// com.blackwindow.syndic.dto.ResidentResponseDTO.java
package com.blackwindow.syndic.dto;

import lombok.Data;

@Data
public class ResidentResponseDTO implements UserResponseDTO {
    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String appartement;
    private String telephone;
    private boolean approved;
    private ResidenceDTO residence; // DTO imbriqué pour afficher la résidence
    private String role; // Ajout du champ role
}