// src/main/java/com/blackwindow/syndic/dto/VoteResponseDTO.java (New for consistency)
package com.blackwindow.syndic.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VoteResponseDTO {
    private Long idResident;
    private Long idResolution;
    private String choix; // String representation of Choix enum
    private String dateVote; // ISO date string
    private String description;


}