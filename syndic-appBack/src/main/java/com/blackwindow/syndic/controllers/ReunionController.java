package com.blackwindow.syndic.controllers;

import com.blackwindow.syndic.dto.*;
import com.blackwindow.syndic.entities.*;
import com.blackwindow.syndic.mapper.NotificationMapper;
import com.blackwindow.syndic.mapper.ReunionMapper;
import com.blackwindow.syndic.mapper.ResolutionMapper;
import com.blackwindow.syndic.repositories.CompteRenduRepository;
import com.blackwindow.syndic.repositories.ResolutionRepository;
import com.blackwindow.syndic.repositories.VoteRepository;
import com.blackwindow.syndic.services.ReunionService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reunions")
public class ReunionController {

    private static final Logger logger = LoggerFactory.getLogger(ReunionController.class);

    private final ReunionService reunionService;
    private final ReunionMapper reunionMapper;
    private final ResolutionRepository resolutionRepository;
    private final CompteRenduRepository compteRenduRepository;
    private final ResolutionMapper resolutionMapper;
    private final NotificationMapper notificationMapper;
    private final VoteRepository voteRepository;
    private final ObjectMapper objectMapper;

    @Autowired
    public ReunionController(ReunionService reunionService, ReunionMapper reunionMapper,
                             ResolutionRepository resolutionRepository,
                             CompteRenduRepository compteRenduRepository, ResolutionMapper resolutionMapper,
                             NotificationMapper notificationMapper, VoteRepository voteRepository,
                             ObjectMapper objectMapper) {
        this.reunionService = reunionService;
        this.reunionMapper = reunionMapper;
        this.resolutionRepository = resolutionRepository;
        this.compteRenduRepository = compteRenduRepository;
        this.resolutionMapper = resolutionMapper;
        this.notificationMapper = notificationMapper;
        this.voteRepository = voteRepository;
        this.objectMapper = objectMapper;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ReunionResponseDTO> createReunion(
            HttpServletRequest request,
            @RequestParam("titre") String titre,
            @RequestParam("date") String date,
            @RequestParam("ordreDuJour") String ordreDuJour,
            @RequestParam("allowResidentAgenda") boolean allowResidentAgenda,
            @RequestParam(value = "minutes", required = false) String minutes,
            @RequestParam("location") String location,
            @RequestParam("idResidence") Long idResidence,
            @RequestParam("participantIds") String participantIdsJson,
            @RequestParam("createdById") Long createdById,
            @RequestPart(value = "documents", required = false) List<MultipartFile> documents,
            Authentication authentication) {

        logger.debug("Received createReunion request to /api/reunions with Content-Type: {}", request.getContentType());
        logger.debug("Received createReunion request with titre: {}, date: {}", titre, date);

        ReunionRequestDTO dto = new ReunionRequestDTO();
        dto.setTitre(titre);
        dto.setDate(LocalDate.parse(date));
        dto.setOrdreDuJour(ordreDuJour);
        dto.setAllowResidentAgenda(allowResidentAgenda);
        dto.setMinutes(minutes != null ? minutes : "");
        
        // Validate and set location
        try {
            dto.setLocation(LocationType.valueOf(location.toUpperCase()));
        } catch (IllegalArgumentException e) {
            logger.error("Invalid location type: {}", location);
            throw new IllegalArgumentException("Invalid location type: '" + location + "'. Valid values are: " + 
                String.join(", ", java.util.Arrays.stream(LocationType.values())
                    .map(Enum::name)
                    .toArray(String[]::new)));
        }
        
        dto.setIdResidence(idResidence);

        List<Long> participantIds = parseParticipantIds(participantIdsJson);
        dto.setParticipantIds(participantIds);

        if (documents != null && !documents.isEmpty()) {
            List<DocumentRequestDTO> documentDtos = documents.stream()
                    .filter(file -> file != null && !file.isEmpty())
                    .map(file -> {
                        DocumentRequestDTO docDto = new DocumentRequestDTO();
                        docDto.setNomFichier(file.getOriginalFilename());
                        docDto.setFile(file);
                        docDto.setType(deriveTypeFromFile(file));
                        docDto.setCreatedById(createdById);
                        docDto.setIdReunion(null);
                        return docDto;
                    })
                    .collect(Collectors.toList());
            dto.setDocuments(documentDtos);
        } else {
            dto.setDocuments(new ArrayList<>());
        }

        ReunionResponseDTO response = reunionService.createReunion(dto, participantIds, authentication);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<ReunionResponseDTO>> getAllReunions() {
        List<ReunionResponseDTO> reunions = reunionService.getAllReunions().stream()
                .map(reunionMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(reunions);
    }

    @GetMapping("/{idReunion}")
    public ResponseEntity<ReunionResponseDTO> getReunionById(@PathVariable Long idReunion) {
        Reunion reunion = reunionService.getReunionById(idReunion);
        return ResponseEntity.ok(reunionMapper.toDto(reunion));
    }

    @GetMapping("/upcoming")
    public ResponseEntity<List<ReunionResponseDTO>> getUpcomingReunions() {
        List<ReunionResponseDTO> upcoming = reunionService.getUpcomingReunions().stream()
                .map(reunionMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(upcoming);
    }

    @GetMapping("/syndic/{syndicId}")
    @PreAuthorize("hasRole('SYNDIC') or hasRole('ADMIN')")
    public ResponseEntity<List<ReunionResponseDTO>> getReunionsBySyndicId(@PathVariable Long syndicId) {
        logger.debug("Fetching reunions for syndic ID: {}", syndicId);
        List<ReunionResponseDTO> reunions = reunionService.getReunionsBySyndicId(syndicId).stream()
                .map(reunionMapper::toDto)
                .collect(Collectors.toList());
        logger.debug("Found {} reunions for syndic ID: {}", reunions.size(), syndicId);
        return ResponseEntity.ok(reunions);
    }

    @PutMapping("/{idReunion}")
    public ResponseEntity<ReunionResponseDTO> updateReunion(
            @PathVariable Long idReunion,
            @RequestBody ReunionRequestDTO dto) {
        Reunion reunion = reunionService.updateReunion(idReunion, dto);
        return ResponseEntity.ok(reunionMapper.toDto(reunion));
    }

    @DeleteMapping("/{idReunion}")
    public ResponseEntity<Void> deleteReunion(@PathVariable Long idReunion) {
        reunionService.deleteReunion(idReunion);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{idReunion}/agenda-items")
    public ResponseEntity<AgendaItemResponseDTO> addAgendaItem(
            @PathVariable Long idReunion,
            @RequestBody AgendaItemRequestDTO dto,
            Authentication authentication) {
        logger.debug("Received addAgendaItem request for reunion {} with description: {}", idReunion, dto.getDescription());

        if (dto.getDescription() == null || dto.getDescription().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(new AgendaItemResponseDTO());
        }

        // Determine if the creator is a syndic
        boolean isSyndic = authentication != null && authentication.isAuthenticated() &&
                authentication.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_SYNDIC"));

        AgendaItem agendaItem = reunionService.addAgendaItem(idReunion, dto.getDescription(),
                isSyndic ? null : dto.getIdResident(), isSyndic);
        AgendaItemResponseDTO response = new AgendaItemResponseDTO();
        response.setIdAgendaItem(agendaItem.getIdAgendaItem());
        response.setDescription(agendaItem.getDescription());
        response.setProposedByResident(agendaItem.isProposedByResident());
        response.setIdResident(agendaItem.getResident() != null ? agendaItem.getResident().getId() : null);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{idReunion}/participants/{idResident}")
    public ResponseEntity<ParticipantResponseDTO> updateParticipantStatus(
            @PathVariable Long idReunion,
            @PathVariable Long idResident,
            @RequestParam ParticipationStatus status) {
        reunionService.updateParticipantStatus(idReunion, idResident, status);
        ParticipantResponseDTO response = new ParticipantResponseDTO();
        response.setIdResident(idResident);
        response.setResidentName("Resident " + idResident);
        response.setStatus(status);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{idReunion}/resolutions")
    public ResponseEntity<ResolutionResponseDTO> createResolution(
            @PathVariable Long idReunion,
            @RequestBody ResolutionRequestDTO dto) {
        Resolution resolution = reunionService.createResolution(idReunion, dto);
        return ResponseEntity.ok(resolutionMapper.toDto(resolution));
    }

    @PostMapping("/votes")
    public ResponseEntity<VoteResponseDTO> castVote(@RequestBody VoteRequestDTO dto) {
        Vote vote = reunionService.castVote(dto.getIdResident(), dto.getIdResolution(), dto.getChoix());
        VoteResponseDTO response = new VoteResponseDTO();
        response.setIdResident(vote.getIdResident());
        response.setIdResolution(vote.getIdResolution());
        response.setChoix(vote.getChoix() != null ? vote.getChoix().toString() : "");
        response.setDateVote(vote.getDateVote() != null ? vote.getDateVote().toString() : "");
        return ResponseEntity.ok(response);
    }


    @GetMapping("/votes/all/{resolutionId}")
    @PreAuthorize("hasRole('SYNDIC')") // Restrict to syndics
    public ResponseEntity<List<Map<String, String>>> getAllVotesByResolution(@PathVariable Long resolutionId) {
        logger.debug("Received request to get all votes for resolution ID: {}", resolutionId);

        // Validate resolutionId
        if (resolutionId == null || resolutionId <= 0) {
            return ResponseEntity.badRequest()
                    .body(List.of(Map.of("error", "Invalid resolution ID")));
        }



        // Fetch all votes for the resolution
        List<Vote> votes = voteRepository.findByIdResolution(resolutionId);

        // Map votes to include resident names
        List<Map<String, String>> voteDetails = votes.stream()
                .map(vote -> {
                    Resident resident = vote.getResident();
                    return Map.of(
                            "residentName", resident != null ? resident.getNom() : "Unknown Resident",
                            "choix", vote.getChoix() != null ? vote.getChoix().name() : "N/A"
                    );
                })
                .collect(Collectors.toList());

        logger.debug("Found {} votes for resolution ID: {}", voteDetails.size(), resolutionId);
        return ResponseEntity.ok(voteDetails); // Return 200 OK with empty list if no votes
    }

    @PostMapping("/{idReunion}/notifications")
    public ResponseEntity<NotificationResponseDTO> sendNotification(
            @PathVariable Long idReunion,
            @RequestBody NotificationRequestDTO dto) {
        Notification notification = reunionService.sendNotification(idReunion, dto.getIdResident(), dto.getMessage());
        return ResponseEntity.ok(notificationMapper.toDto(notification));
    }

    @PostMapping("/{idReunion}/compte-rendu")
    public ResponseEntity<CompteRenduResponseDTO> createCompteRendu(
            @PathVariable Long idReunion,
            @RequestBody CompteRenduRequestDTO dto) {
        CompteRendu compteRendu = reunionService.createCompteRendu(idReunion, dto.getContent(), dto.getDecisions());
        CompteRenduResponseDTO response = new CompteRenduResponseDTO();
        response.setIdCompteRendu(compteRendu.getIdCompteRendu());
        response.setContent(compteRendu.getContent());
        response.setDecisions(compteRendu.getDecisions());
        response.setDateCreated(compteRendu.getDateCreated());
        response.setSigned(compteRendu.isSigned());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{idReunion}/compte-rendu")
    public ResponseEntity<CompteRenduResponseDTO> getCompteRendu(@PathVariable Long idReunion) {
        CompteRendu compteRendu = compteRenduRepository.findTopByReunionIdOrderByDateCreatedDesc(idReunion)
                .orElse(null);
        if (compteRendu == null) {
            return ResponseEntity.notFound().build();
        }
        CompteRenduResponseDTO response = new CompteRenduResponseDTO();
        response.setIdCompteRendu(compteRendu.getIdCompteRendu());
        response.setContent(compteRendu.getContent());
        response.setDecisions(compteRendu.getDecisions());
        response.setDateCreated(compteRendu.getDateCreated());
        response.setSigned(compteRendu.isSigned());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{idReunion}/compte-rendu/{idCompteRendu}/sign")
    public ResponseEntity<CompteRenduResponseDTO> signCompteRendu(
            @PathVariable Long idReunion,
            @PathVariable Long idCompteRendu,
            Authentication authentication) {
        CompteRendu compteRendu = reunionService.signCompteRendu(idReunion, idCompteRendu, authentication);
        CompteRenduResponseDTO response = new CompteRenduResponseDTO();
        response.setIdCompteRendu(compteRendu.getIdCompteRendu());
        response.setContent(compteRendu.getContent());
        response.setDecisions(compteRendu.getDecisions());
        response.setDateCreated(compteRendu.getDateCreated());
        response.setSigned(compteRendu.isSigned());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{idReunion}/vote-results")
    public ResponseEntity<Map<String, Long>> getVoteResults(@PathVariable Long idReunion) {
        Map<String, Long> results = reunionService.getVoteResults(idReunion);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/resolutions/{idResolution}/vote-results")
    public ResponseEntity<Map<String, Long>> getVoteResultsByResolution(@PathVariable Long idResolution) {
        Map<String, Long> results = reunionService.getVoteResultsByResolution(idResolution);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/{idReunion}/minutes/pdf")
    public ResponseEntity<byte[]> getMinutesPdf(@PathVariable Long idReunion) throws IOException {
        logger.debug("Requesting PDF minutes for reunion {}", idReunion);
        byte[] pdfBytes = reunionService.generateMinutesPdf(idReunion);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "minutes_" + idReunion + ".pdf");
        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }

    @GetMapping("/resident/{residentId}")
    public ResponseEntity<List<ReunionResponseDTO>> getReunionsByResidentId(@PathVariable Long residentId) {
        List<ReunionResponseDTO> reunions = reunionService.getReunionsByResidentId(residentId).stream()
                .map(reunionMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(reunions);
    }

    @GetMapping("/notifications/resident/{residentId}")
    public ResponseEntity<List<NotificationResponseDTO>> getNotificationsByResidentId(@PathVariable Long residentId) {
        List<NotificationResponseDTO> notifications = reunionService.getNotificationsByResidentId(residentId).stream()
                .map(notificationMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/resolutions/resident/{residentId}")
    public ResponseEntity<Page<ResolutionResponseDTO>> getResolutionsByResidentId(
            @PathVariable Long residentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Resolution> resolutions = reunionService.getResolutionsByResidentId(residentId, pageable);
        Page<ResolutionResponseDTO> response = resolutions.map(resolutionMapper::toDto);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/resolutions/{idResolution}")
    public ResponseEntity<ResolutionResponseDTO> getResolutionById(@PathVariable Long idResolution) {
        Resolution resolution = resolutionRepository.findById(idResolution)
                .orElseThrow(() -> new RuntimeException("Resolution not found: " + idResolution));
        return ResponseEntity.ok(resolutionMapper.toDto(resolution));
    }

    @GetMapping("/votes/{idResident}/{idResolution}")
    public ResponseEntity<VoteResponseDTO> getUserVote(@PathVariable Long idResident, @PathVariable Long idResolution) {
        logger.debug("Received request to get vote for resident ID: {} and resolution ID: {}", idResident, idResolution);

        Vote vote = reunionService.getUserVote(idResident, idResolution);
        if (vote == null) {
            return ResponseEntity.notFound().build();
        }

        VoteResponseDTO response = new VoteResponseDTO();
        response.setIdResident(vote.getIdResident());
        response.setIdResolution(vote.getIdResolution());
        response.setChoix(vote.getChoix() != null ? vote.getChoix().toString() : "");
        response.setDateVote(vote.getDateVote() != null ? vote.getDateVote().toString() : "");
        return ResponseEntity.ok(response);
    }

    // Invitation management endpoints
    @GetMapping("/invitations/resident/{residentId}")
    public ResponseEntity<List<ReunionResponseDTO>> getPendingInvitations(@PathVariable Long residentId) {
        logger.debug("Fetching pending invitations for resident {}", residentId);
        List<ReunionResponseDTO> invitations = reunionService.getPendingInvitations(residentId).stream()
                .map(reunionMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(invitations);
    }

    @GetMapping("/confirmed/resident/{residentId}")
    public ResponseEntity<List<ReunionResponseDTO>> getConfirmedReunions(@PathVariable Long residentId) {
        logger.debug("Fetching confirmed reunions for resident {}", residentId);
        List<ReunionResponseDTO> confirmedReunions = reunionService.getConfirmedReunions(residentId).stream()
                .map(reunionMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(confirmedReunions);
    }

    @PutMapping("/invitations/{idReunion}/accept/{idResident}")
    public ResponseEntity<Map<String, String>> acceptInvitation(
            @PathVariable Long idReunion, 
            @PathVariable Long idResident) {
        logger.debug("Resident {} accepting invitation for reunion {}", idResident, idReunion);
        
        try {
            reunionService.acceptInvitation(idReunion, idResident);
            return ResponseEntity.ok(Map.of(
                "message", "Invitation accepted successfully",
                "status", "CONFIRMED"
            ));
        } catch (Exception e) {
            logger.error("Error accepting invitation: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage()
            ));
        }
    }

    @DeleteMapping("/invitations/{idReunion}/decline/{idResident}")
    public ResponseEntity<Map<String, String>> declineInvitation(
            @PathVariable Long idReunion, 
            @PathVariable Long idResident) {
        logger.debug("Resident {} declining invitation for reunion {}", idResident, idReunion);
        
        try {
            reunionService.declineInvitation(idReunion, idResident);
            return ResponseEntity.ok(Map.of(
                "message", "Invitation declined successfully",
                "status", "DECLINED"
            ));
        } catch (Exception e) {
            logger.error("Error declining invitation: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage()
            ));
        }
    }

    private List<Long> parseParticipantIds(String participantIdsJson) {
        if (participantIdsJson == null || participantIdsJson.trim().isEmpty()) {
            logger.debug("No participant IDs provided, returning empty list");
            return new ArrayList<>();
        }
        
        try {
            // Handle both array format [1,2,3] and comma-separated format "1,2,3"
            String cleanJson = participantIdsJson.trim();
            if (!cleanJson.startsWith("[")) {
                // Convert comma-separated string to JSON array format
                cleanJson = "[" + cleanJson + "]";
            }
            
            List<Long> participantIds = objectMapper.readValue(cleanJson, new TypeReference<List<Long>>(){});
            logger.debug("Parsed participant IDs: {}", participantIds);
            return participantIds != null ? participantIds : new ArrayList<>();
        } catch (Exception e) {
            logger.error("Failed to parse participantIds '{}': {}", participantIdsJson, e.getMessage());
            throw new IllegalArgumentException("Invalid participantIds format. Expected JSON array like [1,2,3] or comma-separated values like '1,2,3'. Error: " + e.getMessage());
        }
    }

    private String deriveTypeFromFile(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename != null) {
            String extension = originalFilename.substring(originalFilename.lastIndexOf('.') + 1).toLowerCase();
            return switch (extension) {
                case "pdf" -> "PDF";
                case "doc", "docx" -> "WORD";
                case "jpg", "jpeg", "png" -> "IMAGE";
                default -> "AUTRE";
            };
        }
        return "AUTRE";
    }
}