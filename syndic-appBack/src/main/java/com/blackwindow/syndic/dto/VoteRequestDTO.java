// src/main/java/com/blackwindow/syndic/dto/VoteRequestDTO.java
package com.blackwindow.syndic.dto;

import lombok.Getter;
import lombok.Setter;

import com.blackwindow.syndic.entities.Choix;

@Getter
@Setter
public class VoteRequestDTO {
    private Long idResident;
    private Long idResolution;
    private Choix choix; // POUR, CONTRE, ABSTENTION
}