package com.blackwindow.syndic.services;

import com.blackwindow.syndic.dto.DocumentRequestDTO;
import com.blackwindow.syndic.dto.DocumentResponseDTO;
import com.blackwindow.syndic.entities.Document;
import com.blackwindow.syndic.entities.Reunion;
import com.blackwindow.syndic.entities.Syndic;
import com.blackwindow.syndic.entities.TypeDocument;
import com.blackwindow.syndic.mapper.DocumentMapper;
import com.blackwindow.syndic.repositories.DocumentRepository;
import com.blackwindow.syndic.repositories.ReunionRepository;
import com.blackwindow.syndic.repositories.SyndicRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;

@Service
public class DocumentService {

    private static final Logger logger = LoggerFactory.getLogger(DocumentService.class);

    // Use a configurable upload directory (e.g., from application.properties)
    @Value("${upload.dir:C:/uploads/}") // Default to C:/uploads/ if not set
    private String UPLOAD_DIR;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private ReunionRepository reunionRepository;

    @Autowired
    private SyndicRepository syndicRepository;

    @Autowired
    private DocumentMapper documentMapper;

    @Transactional
    public DocumentResponseDTO uploadDocument(Long reunionId, DocumentRequestDTO dto, Long createdById) throws IOException {
        logger.debug("Uploading document for reunion {} by syndic {}", reunionId, createdById);

        Reunion reunion = reunionRepository.findById(reunionId)
                .orElseThrow(() -> new RuntimeException("Reunion not found: " + reunionId));
        Syndic syndic = syndicRepository.findById(createdById)
                .orElseThrow(() -> new RuntimeException("Syndic not found: " + createdById));

        if (dto.getFile() == null || dto.getFile().isEmpty()) {
            throw new IllegalArgumentException("No file uploaded");
        }

        // Ensure upload directory exists
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
            logger.info("Created upload directory: {}", uploadPath);
        }

        // Save file to disk
        String fileName = dto.getFile().getOriginalFilename();
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid file name");
        }
        Path filePath = uploadPath.resolve(fileName);
        dto.getFile().transferTo(filePath.toFile());

        // Create and save document entity
        Document document = new Document();
        document.setNomFichier(fileName);
        document.setType(dto.getType() != null ? TypeDocument.valueOf(dto.getType().toUpperCase()) : TypeDocument.AUTRE);
        document.setUrl("/api/documents/download/" + fileName); // Adjust based on your download endpoint
        document.setDateAjout(LocalDate.now());
        document.setCreatedBy(syndic);
        document.setReunion(reunion);

        Document savedDocument = documentRepository.save(document);
        logger.debug("Document uploaded with id: {}", savedDocument.getIdDocument());

        return documentMapper.toDto(savedDocument);
    }

    @Transactional(readOnly = true)
    public DocumentResponseDTO getDocumentById(Long idDocument) {
        logger.debug("Retrieving document with id: {}", idDocument);
        Document document = documentRepository.findById(idDocument)
                .orElseThrow(() -> new RuntimeException("Document not found: " + idDocument));
        return documentMapper.toDto(document);
    }

    @Transactional
    public void deleteDocument(Long idDocument) {
        logger.debug("Deleting document with id: {}", idDocument);
        Document document = documentRepository.findById(idDocument)
                .orElseThrow(() -> new RuntimeException("Document not found: " + idDocument));

        // Delete the file from disk
        Path filePath = Paths.get(UPLOAD_DIR + document.getNomFichier());
        try {
            Files.deleteIfExists(filePath);
            logger.info("Deleted file from disk: {}", filePath);
        } catch (IOException e) {
            logger.warn("Failed to delete file {} from disk: {}", document.getNomFichier(), e.getMessage());
        }

        documentRepository.delete(document);
    }
}