package com.blackwindow.syndic.dto;

import com.blackwindow.syndic.entities.LocationType;
import com.blackwindow.syndic.entities.ReunionStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class ReunionResponseDTO {
    private Long idReunion;
    private String titre;
    private LocalDate date;
    private String ordreDuJour;
    private ReunionStatus status;
    private boolean allowResidentAgenda;
    private String minutes;
    private Long idResidence;
    private List<ParticipantResponseDTO> participants;
    private List<DocumentResponseDTO> documents;
    private List<AgendaItemResponseDTO> agendaItems;
    private List<ResolutionResponseDTO> resolutions;
    private LocationType location;
}