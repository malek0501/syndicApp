package com.blackwindow.syndic.controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.blackwindow.syndic.repositories.ResidentRepository;

@RestController
@RequestMapping("/api/incidents")
public class IncidentImageController {

    private static final Logger logger = LoggerFactory.getLogger(IncidentImageController.class);
    
    @org.springframework.beans.factory.annotation.Value("${upload.dir}")
    private String uploadDir;

    @Autowired
    private ResidentRepository residentRepository;

    @PostMapping(value = "/upload-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('RESIDENT')")
    public ResponseEntity<?> uploadIncidentImage(@RequestParam("file") MultipartFile file, Principal principal) {
        try {
            String email = principal.getName();
            var resident = residentRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Resident not found: " + email));

            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Fichier vide"));
            }

            // Validate file type
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return ResponseEntity.badRequest().body(Map.of("error", "Le fichier doit être une image"));
            }

            // Validate file size (max 5MB)
            long maxSize = 5 * 1024 * 1024; // 5MB
            if (file.getSize() > maxSize) {
                return ResponseEntity.badRequest().body(Map.of("error", "La taille du fichier ne doit pas dépasser 5MB"));
            }

            // Create upload directory if it doesn't exist
            Path uploadPath = Paths.get(uploadDir, "incidents");
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                    ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                    : ".jpg";
            String uniqueFilename = "incident_" + resident.getId() + "_" + UUID.randomUUID().toString() + extension;

            // Save file
            Path filePath = uploadPath.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), filePath);

            logger.info("🖼️ Image uploaded for resident {}: {}", email, uniqueFilename);

            // Return the URL that can be used in incident creation
            String imageUrl = "/api/incidents/images/" + uniqueFilename;
            return ResponseEntity.ok(Map.of(
                    "message", "Image téléchargée avec succès",
                    "imageUrl", imageUrl,
                    "filename", uniqueFilename
            ));

        } catch (IOException e) {
            logger.error("❌ Error uploading image: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors du téléchargement de l'image"));
        } catch (RuntimeException e) {
            logger.error("❌ Error uploading image: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/images/{filename:.+}")
    public ResponseEntity<byte[]> getIncidentImage(@PathVariable String filename) {
        try {
            Path imagePath = Paths.get(uploadDir, "incidents", filename);
            if (!Files.exists(imagePath)) {
                logger.warn("Image not found: {}", imagePath);
                return ResponseEntity.notFound().build();
            }

            byte[] imageBytes = Files.readAllBytes(imagePath);
            String contentType = Files.probeContentType(imagePath);
            
            if (contentType == null) {
                // Fallback based on extension
                String lowerFilename = filename.toLowerCase();
                if (lowerFilename.endsWith(".png")) {
                    contentType = "image/png";
                } else if (lowerFilename.endsWith(".gif")) {
                    contentType = "image/gif";
                } else {
                    contentType = "image/jpeg";
                }
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(imageBytes);

        } catch (IOException e) {
            logger.error("❌ Error retrieving image {}: {}", filename, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}