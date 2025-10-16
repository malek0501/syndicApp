// com.blackwindow.syndic.dto.SyndicResponseDTO.java
package com.blackwindow.syndic.dto;

import lombok.Data;

@Data
public class SyndicResponseDTO implements UserResponseDTO {
    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String role; // Ajout du champ role
}