package com.blackwindow.syndic.mapper;

import java.util.ArrayList;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.blackwindow.syndic.dto.ReunionRequestDTO;
import com.blackwindow.syndic.dto.ReunionResponseDTO;
import com.blackwindow.syndic.entities.Reunion;
import com.blackwindow.syndic.repositories.ResidenceRepository;

@Component
public class ReunionMapper {

    @Autowired
    private ResidenceRepository residenceRepository;
    @Autowired
    private ParticipantMapper participantMapper;
    @Autowired
    private DocumentMapper documentMapper;
    @Autowired
    private AgendaItemMapper agendaItemMapper;
    @Autowired
    private ResolutionMapper resolutionMapper;

    public Reunion toEntity(ReunionRequestDTO dto) {
        Reunion reunion = new Reunion();
        reunion.setTitre(dto.getTitre());
        reunion.setDate(dto.getDate());
        reunion.setOrdreDuJour(dto.getOrdreDuJour());
        reunion.setAllowResidentAgenda(dto.isAllowResidentAgenda());
        reunion.setMinutes(dto.getMinutes());
        reunion.setLocation(dto.getLocation());
        reunion.setResidence(residenceRepository.findById(dto.getIdResidence())
                .orElseThrow(() -> new RuntimeException("Residence not found: " + dto.getIdResidence())));
        return reunion;
    }

    public ReunionResponseDTO toDto(Reunion reunion) {
        ReunionResponseDTO dto = new ReunionResponseDTO();
        dto.setIdReunion(reunion.getIdReunion());
        dto.setTitre(reunion.getTitre());
        dto.setDate(reunion.getDate());
        dto.setOrdreDuJour(reunion.getOrdreDuJour());
        dto.setStatus(reunion.getStatus());
        dto.setAllowResidentAgenda(reunion.isAllowResidentAgenda());
        dto.setMinutes(reunion.getMinutes());
        dto.setIdResidence(reunion.getResidence() != null ? reunion.getResidence().getIdResidence() : null);
        dto.setLocation(reunion.getLocation());

        if (reunion.getParticipants() != null && !reunion.getParticipants().isEmpty()) {
            dto.setParticipants(reunion.getParticipants().stream()
                    .map(participantMapper::toDto)
                    .collect(Collectors.toList()));
        } else {
            dto.setParticipants(new ArrayList<>());
        }

        if (reunion.getDocuments() != null && !reunion.getDocuments().isEmpty()) {
            dto.setDocuments(reunion.getDocuments().stream()
                    .map(documentMapper::toDto)
                    .collect(Collectors.toList()));
        } else {
            dto.setDocuments(new ArrayList<>());
        }

        if (reunion.getAgendaItems() != null && !reunion.getAgendaItems().isEmpty()) {
            dto.setAgendaItems(reunion.getAgendaItems().stream()
                    .map(agendaItemMapper::toDto)
                    .collect(Collectors.toList()));
        } else {
            dto.setAgendaItems(new ArrayList<>());
        }

        if (reunion.getResolutions() != null && !reunion.getResolutions().isEmpty()) {
            dto.setResolutions(reunion.getResolutions().stream()
                    .map(resolutionMapper::toDto)
                    .collect(Collectors.toList()));
        } else {
            dto.setResolutions(new ArrayList<>());
        }

        return dto;
    }
}