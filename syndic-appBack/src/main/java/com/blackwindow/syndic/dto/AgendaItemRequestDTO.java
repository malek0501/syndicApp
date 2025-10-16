// src/main/java/com/blackwindow/syndic/dto/AgendaItemRequestDTO.java
package com.blackwindow.syndic.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AgendaItemRequestDTO {
    private String description;
    private Long idResident; // Resident proposing the item
}