// src/main/java/com/blackwindow/syndic/mapper/ParticipantMapper.java
package com.blackwindow.syndic.mapper;

import com.blackwindow.syndic.dto.ParticipantRequestDTO;
import com.blackwindow.syndic.dto.ParticipantResponseDTO;
import com.blackwindow.syndic.entities.Participant;
import com.blackwindow.syndic.entities.ParticipantId;
import com.blackwindow.syndic.repositories.ResidentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ParticipantMapper {

    @Autowired
    private ResidentRepository residentRepository;

    public Participant toEntity(ParticipantRequestDTO dto) {
        Participant participant = new Participant();
        participant.setId(new ParticipantId(dto.getIdResident(), dto.getIdReunion()));
        participant.setStatus(dto.getStatus());
        return participant;
    }

    public ParticipantResponseDTO toDto(Participant participant) {
        ParticipantResponseDTO dto = new ParticipantResponseDTO();
        dto.setIdResident(participant.getId().getIdResident());
        dto.setResidentName(residentRepository.findById(participant.getId().getIdResident())
                .map(resident -> resident.getNom() != null ? resident.getNom() : "Unknown") // Adjust to your fields
                .orElse("Unknown"));
        dto.setStatus(participant.getStatus());
        return dto;
    }
}