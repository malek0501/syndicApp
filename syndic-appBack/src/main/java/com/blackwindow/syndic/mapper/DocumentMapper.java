package com.blackwindow.syndic.mapper;

import com.blackwindow.syndic.dto.DocumentRequestDTO;
import com.blackwindow.syndic.dto.DocumentResponseDTO;
import com.blackwindow.syndic.entities.Document;
import com.blackwindow.syndic.entities.TypeDocument;
import com.blackwindow.syndic.repositories.SyndicRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;

@Component
public class DocumentMapper {

    @Autowired
    private SyndicRepository syndicRepository;

    public Document toEntity(DocumentRequestDTO dto) throws IOException {
        Document document = new Document();
        if (dto.getFile() != null) {
            String uploadDir = "uploads/"; // This will be overridden by DocumentService's UPLOAD_DIR
            String fileName = dto.getFile().getOriginalFilename();
            Path filePath = Paths.get(uploadDir + fileName);
            Files.createDirectories(filePath.getParent());
            dto.getFile().transferTo(filePath.toFile());
            document.setNomFichier(fileName);
            document.setUrl("/api/documents/download/" + fileName); // Adjust URL based on your endpoint
            document.setType(dto.getType() != null ? TypeDocument.valueOf(dto.getType()) : TypeDocument.AUTRE);
        }
        document.setDateAjout(LocalDate.now());
        document.setCreatedBy(dto.getCreatedById() != null ? syndicRepository.findById(dto.getCreatedById()).orElse(null) : null);
        // Reunion is set in the service layer based on idReunion
        return document;
    }

    public DocumentResponseDTO toDto(Document document) {
        DocumentResponseDTO dto = new DocumentResponseDTO();
        dto.setIdDocument(document.getIdDocument());
        dto.setNomFichier(document.getNomFichier());
        dto.setType(document.getType().name());
        dto.setUrl(document.getUrl());
        dto.setDateAjout(document.getDateAjout());
        dto.setCreatedById(document.getCreatedBy() != null ? document.getCreatedBy().getId() : null);
        dto.setIdReunion(document.getReunion() != null ? document.getReunion().getIdReunion() : null);
        return dto;
    }
}