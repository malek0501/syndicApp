// src/main/java/com/blackwindow/syndic/mapper/AgendaItemMapper.java
package com.blackwindow.syndic.mapper;

import com.blackwindow.syndic.dto.AgendaItemRequestDTO;
import com.blackwindow.syndic.dto.AgendaItemResponseDTO;
import com.blackwindow.syndic.entities.AgendaItem;
import com.blackwindow.syndic.repositories.ResidentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AgendaItemMapper {

    @Autowired
    private ResidentRepository residentRepository;

    public AgendaItem toEntity(AgendaItemRequestDTO dto) {
        AgendaItem agendaItem = new AgendaItem();
        agendaItem.setDescription(dto.getDescription());
        agendaItem.setProposedByResident(true); // Assume resident-proposed
        // Resident and Reunion are set in the service layer
        return agendaItem;
    }

    public AgendaItemResponseDTO toDto(AgendaItem agendaItem) {
        AgendaItemResponseDTO dto = new AgendaItemResponseDTO();
        dto.setIdAgendaItem(agendaItem.getIdAgendaItem());
        dto.setDescription(agendaItem.getDescription());
        dto.setProposedByResident(agendaItem.isProposedByResident());
        dto.setIdResident(agendaItem.getResident() != null ? agendaItem.getResident().getId() : null);
        return dto;
    }
}