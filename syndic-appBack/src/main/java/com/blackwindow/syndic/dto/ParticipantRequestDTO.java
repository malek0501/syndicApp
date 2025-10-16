// src/main/java/com/blackwindow/syndic/dto/ParticipantRequestDTO.java
package com.blackwindow.syndic.dto;

import lombok.Getter;
import lombok.Setter;

import com.blackwindow.syndic.entities.ParticipationStatus;

@Getter
@Setter
public class ParticipantRequestDTO {
    private Long idResident;
    private Long idReunion;
    private ParticipationStatus status; // For updating status
}