// src/main/java/com/blackwindow/syndic/dto/ResolutionResponseDTO.java (Unchanged)
package com.blackwindow.syndic.dto;

import com.blackwindow.syndic.entities.ResolutionOutcome;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResolutionResponseDTO {
    private Long idResolution;
    private String titre;
    private String description;
    private ResolutionOutcome outcome;
    private Long reunionId;
}