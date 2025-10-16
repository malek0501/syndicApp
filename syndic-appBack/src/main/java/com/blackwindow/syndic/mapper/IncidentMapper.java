package com.blackwindow.syndic.mapper;

import com.blackwindow.syndic.dto.IncidentRequestDTO;
import com.blackwindow.syndic.dto.IncidentResponseDTO;
import com.blackwindow.syndic.entities.Incident;
import com.blackwindow.syndic.entities.Resident;

import java.time.format.DateTimeFormatter;

public class IncidentMapper {

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static Incident toEntity(IncidentRequestDTO dto, Resident resident) {
        Incident incident = new Incident();
        incident.setTitre(dto.getTitre());
        incident.setDescription(dto.getDescription());
        incident.setPhotoUrl(dto.getPhotoUrl());
        incident.setResident(resident);
        return incident;
    }

    public static IncidentResponseDTO toResponseDTO(Incident incident) {
        IncidentResponseDTO dto = new IncidentResponseDTO();
        dto.setIdIncident(incident.getIdIncident());
        dto.setTitre(incident.getTitre());
        dto.setDescription(incident.getDescription());
        dto.setEtat(incident.getEtat());
        dto.setPhotoUrl(incident.getPhotoUrl());
        
        if (incident.getDateSignalement() != null) {
            dto.setDateSignalement(incident.getDateSignalement().format(formatter));
        }

        if (incident.getResident() != null) {
            Resident resident = incident.getResident();
            dto.setResidentId(resident.getId());
            dto.setResidentNom(resident.getNom());
            dto.setResidentPrenom(resident.getPrenom());
            dto.setResidentEmail(resident.getEmail());
            dto.setResidentAppartement(resident.getAppartement());
            
            if (resident.getResidence() != null) {
                dto.setResidenceId(resident.getResidence().getIdResidence());
                dto.setResidenceNom(resident.getResidence().getNom());
            }
        }

        return dto;
    }

    public static void updateEntityFromDTO(Incident incident, IncidentRequestDTO dto) {
        incident.setTitre(dto.getTitre());
        incident.setDescription(dto.getDescription());
        incident.setPhotoUrl(dto.getPhotoUrl());
    }
}