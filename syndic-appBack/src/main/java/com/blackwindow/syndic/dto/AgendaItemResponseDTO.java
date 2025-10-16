// src/main/java/com/blackwindow/syndic/dto/AgendaItemResponseDTO.java (Unchanged)
package com.blackwindow.syndic.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AgendaItemResponseDTO {
    private Long idAgendaItem;
    private String description;
    private boolean proposedByResident;
    private Long idResident;
}