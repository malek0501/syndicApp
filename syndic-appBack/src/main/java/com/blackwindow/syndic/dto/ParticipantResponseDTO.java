// src/main/java/com/blackwindow/syndic/dto/ParticipantResponseDTO.java (Unchanged)
package com.blackwindow.syndic.dto;

import com.blackwindow.syndic.entities.ParticipationStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ParticipantResponseDTO {
    private Long idResident;
    private String residentName; // Placeholder; fetch real name
    private ParticipationStatus status;
}