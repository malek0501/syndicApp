package com.blackwindow.syndic.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class DocumentResponseDTO {
    private Long idDocument;
    private String nomFichier;
    private String type;
    private String url; // Downloadable URL or path
    private LocalDate dateAjout;
    private Long createdById;
    private Long idReunion;

    public DocumentResponseDTO() {
    }

    public DocumentResponseDTO(Long idDocument, String nomFichier, String type, String url, LocalDate dateAjout, Long createdById, Long idReunion) {
        this.idDocument = idDocument;
        this.nomFichier = nomFichier;
        this.type = type;
        this.url = url;
        this.dateAjout = dateAjout;
        this.createdById = createdById;
        this.idReunion = idReunion;
    }
}