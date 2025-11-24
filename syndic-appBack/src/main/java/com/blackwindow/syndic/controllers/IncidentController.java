package com.blackwindow.syndic.controllers;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.blackwindow.syndic.dto.IncidentRequestDTO;
import com.blackwindow.syndic.dto.IncidentResponseDTO;
import com.blackwindow.syndic.dto.IncidentStatusUpdateDTO;
import com.blackwindow.syndic.entities.EtatIncident;
import com.blackwindow.syndic.repositories.ResidentRepository;
import com.blackwindow.syndic.repositories.SyndicRepository;
import com.blackwindow.syndic.services.IncidentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/incidents")
@CrossOrigin(origins = "http://localhost:4200")
public class IncidentController {

    private static final Logger logger = LoggerFactory.getLogger(IncidentController.class);

    @Autowired
    private IncidentService incidentService;

    @Autowired
    private ResidentRepository residentRepository;

    @Autowired
    private SyndicRepository syndicRepository;

    // Resident endpoints
    @PostMapping("/resident/create")
    @PreAuthorize("hasRole('RESIDENT')")
    public ResponseEntity<?> createIncident(@Valid @RequestBody IncidentRequestDTO incidentDTO, Principal principal) {
        try {
            String email = principal.getName();
            var resident = residentRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Resident not found: " + email));

            logger.info("🏠 Creating incident for resident: {}", email);

            IncidentResponseDTO createdIncident = incidentService.createIncident(incidentDTO, resident.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(createdIncident);

        } catch (RuntimeException e) {
            logger.error("❌ Error creating incident: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/resident/my-incidents")
    @PreAuthorize("hasRole('RESIDENT')")
    public ResponseEntity<?> getMyIncidents(Principal principal) {
        try {
            String email = principal.getName();
            var resident = residentRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Resident not found: " + email));

            logger.debug("Fetching incidents for resident: {}", email);

            List<IncidentResponseDTO> incidents = incidentService.getIncidentsByResident(resident.getId());
            return ResponseEntity.ok(incidents);

        } catch (RuntimeException e) {
            logger.error("❌ Error fetching incidents: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/resident/{incidentId}")
    @PreAuthorize("hasRole('RESIDENT')")
    public ResponseEntity<?> updateIncident(@PathVariable Long incidentId, 
                                          @Valid @RequestBody IncidentRequestDTO incidentDTO, 
                                          Principal principal) {
        try {
            String email = principal.getName();
            var resident = residentRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Resident not found: " + email));

            logger.info("🔄 Updating incident {} for resident: {}", incidentId, email);

            IncidentResponseDTO updatedIncident = incidentService.updateIncident(incidentId, incidentDTO, resident.getId());
            return ResponseEntity.ok(updatedIncident);

        } catch (RuntimeException e) {
            logger.error("❌ Error updating incident: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/resident/{incidentId}")
    @PreAuthorize("hasRole('RESIDENT')")
    public ResponseEntity<?> deleteIncident(@PathVariable Long incidentId, Principal principal) {
        try {
            String email = principal.getName();
            var resident = residentRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Resident not found: " + email));

            logger.info("🗑️ Deleting incident {} for resident: {}", incidentId, email);

            incidentService.deleteIncident(incidentId, resident.getId());
            return ResponseEntity.ok(Map.of("message", "Incident deleted successfully"));

        } catch (RuntimeException e) {
            logger.error("❌ Error deleting incident: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Syndic endpoints
    @GetMapping("/syndic/all")
    @PreAuthorize("hasRole('SYNDIC')")
    public ResponseEntity<?> getAllIncidentsForSyndic(Principal principal) {
        try {
            String email = principal.getName();
            var syndic = syndicRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Syndic not found: " + email));

            logger.debug("Fetching all incidents for syndic: {}", email);

            List<IncidentResponseDTO> incidents = incidentService.getIncidentsBySyndic(syndic.getId());
            return ResponseEntity.ok(incidents);

        } catch (RuntimeException e) {
            logger.error("❌ Error fetching incidents for syndic: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/syndic/residence/{residenceId}")
    @PreAuthorize("hasRole('SYNDIC')")
    public ResponseEntity<?> getIncidentsByResidence(@PathVariable Long residenceId, Principal principal) {
        try {
            String email = principal.getName();
            logger.debug("Fetching incidents for residence {} by syndic: {}", residenceId, email);

            List<IncidentResponseDTO> incidents = incidentService.getIncidentsByResidence(residenceId);
            return ResponseEntity.ok(incidents);

        } catch (RuntimeException e) {
            logger.error("❌ Error fetching incidents by residence: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/syndic/{incidentId}/status")
    @PreAuthorize("hasRole('SYNDIC')")
    public ResponseEntity<?> updateIncidentStatus(@PathVariable Long incidentId, 
                                                @Valid @RequestBody IncidentStatusUpdateDTO statusDTO, 
                                                Principal principal) {
        try {
            String email = principal.getName();
            var syndic = syndicRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Syndic not found: " + email));

            logger.info("🔄 Updating incident {} status to {} by syndic: {}", 
                       incidentId, statusDTO.getEtat(), email);

            IncidentResponseDTO updatedIncident = incidentService.updateIncidentStatus(incidentId, statusDTO, syndic.getId());
            return ResponseEntity.ok(updatedIncident);
        } catch (Exception e) {
            logger.error("❌ Error updating incident status: ", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/syndic/count/{status}")
    @PreAuthorize("hasRole('SYNDIC')")
    public ResponseEntity<?> countIncidentsByStatus(@PathVariable String status, Principal principal) {
        try {
            String email = principal.getName();
            var syndic = syndicRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Syndic not found: " + email));

            EtatIncident etat = EtatIncident.valueOf(status.toUpperCase());
            Long count = incidentService.countIncidentsByStatus(syndic.getId(), etat);
            
            return ResponseEntity.ok(Map.of("count", count));

        } catch (IllegalArgumentException e) {
            logger.error("❌ Invalid status: {}", status);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Invalid status: " + status));
        } catch (RuntimeException e) {
            logger.error("❌ Error counting incidents: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Common endpoint
    @GetMapping("/{incidentId}")
    @PreAuthorize("hasRole('RESIDENT') or hasRole('SYNDIC')")
    public ResponseEntity<?> getIncidentById(@PathVariable Long incidentId, Principal principal) {
        try {
            logger.debug("Fetching incident with ID: {} for user: {}", incidentId, principal.getName());

            IncidentResponseDTO incident = incidentService.getIncidentById(incidentId);
            return ResponseEntity.ok(incident);

        } catch (RuntimeException e) {
            logger.error("❌ Error fetching incident: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('SYNDIC')")
    public ResponseEntity<?> getIncidentsByStatus(@PathVariable String status) {
        try {
            EtatIncident etat = EtatIncident.valueOf(status.toUpperCase());
            List<IncidentResponseDTO> incidents = incidentService.getIncidentsByStatus(etat);
            return ResponseEntity.ok(incidents);

        } catch (IllegalArgumentException e) {
            logger.error("❌ Invalid status: {}", status);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Invalid status: " + status));
        }
    }
}