package com.blackwindow.syndic.dto;

import java.time.LocalDate;
import java.util.List;

import com.blackwindow.syndic.entities.LocationType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReunionRequestDTO {
    private String titre;
    private LocalDate date;
    private String ordreDuJour;
    private boolean allowResidentAgenda;
    private String minutes;
    private LocationType location;
    private Long idResidence;
    private List<Long> participantIds;
    private List<DocumentRequestDTO> documents; // Updated to use DocumentRequestDTO with file

    public ReunionRequestDTO() {
    }

    public ReunionRequestDTO(String titre, LocalDate date, String ordreDuJour, Long idResidence,
                             boolean allowResidentAgenda, List<Long> participantIds, List<DocumentRequestDTO> documents,
                             String minutes, LocationType location) {
        this.titre = titre;
        this.date = date;
        this.ordreDuJour = ordreDuJour;
        this.idResidence = idResidence;
        this.allowResidentAgenda = allowResidentAgenda;
        this.participantIds = participantIds;
        this.documents = documents;
        this.minutes = minutes;
        this.location = location;
    }
}