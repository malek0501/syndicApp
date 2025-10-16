// src/main/java/com/blackwindow/syndic/mapper/ResolutionMapper.java
package com.blackwindow.syndic.mapper;

import com.blackwindow.syndic.dto.ResolutionRequestDTO;
import com.blackwindow.syndic.dto.ResolutionResponseDTO;
import com.blackwindow.syndic.entities.Resolution;
import org.springframework.stereotype.Component;

@Component
public class ResolutionMapper {

    public Resolution toEntity(ResolutionRequestDTO dto) {
        Resolution resolution = new Resolution();
        resolution.setTitre(dto.getTitre());
        resolution.setDescription(dto.getDescription());
        // Reunion is set in the service layer
        return resolution;
    }

    public ResolutionResponseDTO toDto(Resolution resolution) {
        ResolutionResponseDTO dto = new ResolutionResponseDTO();
        dto.setIdResolution(resolution.getIdResolution());
        dto.setTitre(resolution.getTitre());
        dto.setDescription(resolution.getDescription());
        dto.setOutcome(resolution.getOutcome());
        dto.setReunionId(resolution.getReunion() != null ? resolution.getReunion().getIdReunion() : null); // Map reunionId
        return dto;
    }
}