package com.blackwindow.syndic.controllers;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.blackwindow.syndic.dto.DocumentRequestDTO;
import com.blackwindow.syndic.dto.DocumentResponseDTO;
import com.blackwindow.syndic.services.DocumentService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private static final Logger logger = LoggerFactory.getLogger(DocumentController.class);

    @Autowired
    private DocumentService documentService;

        @PostMapping(value = "/upload/{reunionId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DocumentResponseDTO> uploadDocument(
            HttpServletRequest request,
            @PathVariable Long reunionId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam("createdById") Long createdById,
            Authentication authentication) throws IOException {

        logger.debug("Received request to /api/documents/upload/{} with Content-Type: {}", reunionId, request.getContentType());

        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        DocumentRequestDTO dto = new DocumentRequestDTO();
        dto.setFile(file);
        dto.setType(type != null ? type : "DOCUMENT");
        dto.setCreatedById(createdById);
        dto.setIdReunion(reunionId); // Ensure reunionId is set in the DTO

        DocumentResponseDTO response = documentService.uploadDocument(reunionId, dto, createdById);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/download/{fileName:.+}")
    public ResponseEntity<Resource> downloadDocument(@PathVariable String fileName) throws MalformedURLException {
        logger.debug("Downloading file: {}", fileName);
        Path filePath = Paths.get("/home/malek/uploads/" + fileName).toAbsolutePath().normalize(); // Match UPLOAD_DIR
        Resource resource = new UrlResource(filePath.toUri());
        if (resource.exists() && resource.isReadable()) {
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{idDocument}")
    public ResponseEntity<DocumentResponseDTO> getDocumentById(@PathVariable Long idDocument) {
        DocumentResponseDTO document = documentService.getDocumentById(idDocument);
        return ResponseEntity.ok(document);
    }

    @DeleteMapping("/{idDocument}")
    public ResponseEntity<Void> deleteDocument(@PathVariable Long idDocument, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        documentService.deleteDocument(idDocument);
        return ResponseEntity.noContent().build();
    }
}