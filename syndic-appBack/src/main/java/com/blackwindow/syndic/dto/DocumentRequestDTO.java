package com.blackwindow.syndic.dto;

import org.springframework.web.multipart.MultipartFile;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DocumentRequestDTO {
    private String nomFichier; // File name provided by user
    private MultipartFile file; // Uploaded file
    private String type; // Document type (e.g., PDF)
    private Long createdById; // Reference to Syndic.id
    private Long idReunion;

    public DocumentRequestDTO() {
    }

    public DocumentRequestDTO(String nomFichier, MultipartFile file, String type, Long createdById, Long idReunion) {
        this.nomFichier = nomFichier;
        this.file = file;
        this.type = type;
        this.createdById = createdById;
        this.idReunion = idReunion;
    }
}