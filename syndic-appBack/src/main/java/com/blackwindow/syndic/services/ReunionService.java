package com.blackwindow.syndic.services;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.blackwindow.syndic.dto.DocumentRequestDTO;
import com.blackwindow.syndic.dto.ResolutionRequestDTO;
import com.blackwindow.syndic.dto.ReunionRequestDTO;
import com.blackwindow.syndic.dto.ReunionResponseDTO;
import com.blackwindow.syndic.entities.AgendaItem;
import com.blackwindow.syndic.entities.Choix;
import com.blackwindow.syndic.entities.CompteRendu;
import com.blackwindow.syndic.entities.Document;
import com.blackwindow.syndic.entities.LocationType;
import com.blackwindow.syndic.entities.Notification;
import com.blackwindow.syndic.entities.Participant;
import com.blackwindow.syndic.entities.ParticipantId;
import com.blackwindow.syndic.entities.ParticipationStatus;
import com.blackwindow.syndic.entities.Resident;
import com.blackwindow.syndic.entities.Resolution;
import com.blackwindow.syndic.entities.Reunion;
import com.blackwindow.syndic.entities.ReunionStatus;
import com.blackwindow.syndic.entities.Syndic;
import com.blackwindow.syndic.entities.TypeDocument;
import com.blackwindow.syndic.entities.Vote;
import com.blackwindow.syndic.mapper.ReunionMapper;
import com.blackwindow.syndic.repositories.AgendaItemRepository;
import com.blackwindow.syndic.repositories.CompteRenduRepository;
import com.blackwindow.syndic.repositories.DocumentRepository;
import com.blackwindow.syndic.repositories.NotificationRepository;
import com.blackwindow.syndic.repositories.ParticipantRepository;
import com.blackwindow.syndic.repositories.ResidenceRepository;
import com.blackwindow.syndic.repositories.ResidentRepository;
import com.blackwindow.syndic.repositories.ResolutionRepository;
import com.blackwindow.syndic.repositories.ReunionRepository;
import com.blackwindow.syndic.repositories.SyndicRepository;
import com.blackwindow.syndic.repositories.VoteRepository;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.validation.ValidationException;

@Service
public class ReunionService {

    private static final Logger logger = LoggerFactory.getLogger(ReunionService.class);
    private static final String UPLOAD_DIR = "uploads/";

    private final JavaMailSender mailSender;
    private final ReunionRepository reunionRepository;
    private final ResidentRepository residentRepository;
    private final ParticipantRepository participantRepository;
    private final AgendaItemRepository agendaItemRepository;
    private final ResolutionRepository resolutionRepository;
    private final NotificationRepository notificationRepository;
    private final VoteRepository voteRepository;
    private final DocumentRepository documentRepository;
    private final ResidenceRepository residenceRepository;
    private final ReunionMapper reunionMapper;
    private final SyndicRepository syndicRepository;
    private final CompteRenduRepository compteRenduRepository;

    @Autowired
    public ReunionService(ReunionRepository reunionRepository, ResidentRepository residentRepository,
                          ParticipantRepository participantRepository, AgendaItemRepository agendaItemRepository,
                          ResolutionRepository resolutionRepository, NotificationRepository notificationRepository,
                          VoteRepository voteRepository, DocumentRepository documentRepository,
                          ResidenceRepository residenceRepository, ReunionMapper reunionMapper,
                          SyndicRepository syndicRepository, CompteRenduRepository compteRenduRepository,
                          JavaMailSender mailSender) {
        this.mailSender = mailSender;
        this.reunionRepository = reunionRepository;
        this.residentRepository = residentRepository;
        this.participantRepository = participantRepository;
        this.agendaItemRepository = agendaItemRepository;
        this.resolutionRepository = resolutionRepository;
        this.notificationRepository = notificationRepository;
        this.voteRepository = voteRepository;
        this.documentRepository = documentRepository;
        this.residenceRepository = residenceRepository;
        this.reunionMapper = reunionMapper;
        this.syndicRepository = syndicRepository;
        this.compteRenduRepository = compteRenduRepository;
    }

    @Transactional
    public ReunionResponseDTO createReunion(ReunionRequestDTO dto, List<Long> participantIds, Authentication authentication) {
        // Validate required fields
        if (dto.getTitre() == null || dto.getTitre().trim().isEmpty()) {
            throw new IllegalArgumentException("Reunion title is required");
        }
        if (dto.getDate() == null) {
            throw new IllegalArgumentException("Reunion date is required");
        }
        if (dto.getIdResidence() == null) {
            throw new IllegalArgumentException("Residence ID is required");
        }

        Reunion reunion = reunionMapper.toEntity(dto);
        reunion.setStatus(ReunionStatus.PLANNED);

        // Improved syndic resolution with better error handling
        Syndic syndic = null;
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            syndic = syndicRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Syndic not found with email: " + email));
            logger.debug("Using authenticated syndic: {}", email);
        } else {
            // Try to find any available syndic as fallback
            List<Syndic> availableSyndics = syndicRepository.findAll();
            if (!availableSyndics.isEmpty()) {
                syndic = availableSyndics.get(0);
                logger.warn("No authentication provided, using first available syndic: {}", syndic.getEmail());
            } else {
                throw new RuntimeException("No syndic found in the system. Please ensure at least one syndic exists.");
            }
        }
        reunion.setResidence(residenceRepository.findById(dto.getIdResidence())
                .orElseThrow(() -> new RuntimeException("Residence not found: " + dto.getIdResidence())));

        Reunion savedReunion = reunionRepository.save(reunion);
        logger.debug("Saved Reunion with idReunion: {}", savedReunion.getIdReunion());

        if (participantIds != null && !participantIds.isEmpty()) {
            logger.debug("Processing participantIds: {}", participantIds);

            // Validate all participant IDs exist and are approved residents
            List<Long> invalidResidentIds = participantIds.stream()
                    .filter(id -> {
                        if (id == null || id <= 0) return true;
                        return !residentRepository.existsById(id);
                    })
                    .toList();
            if (!invalidResidentIds.isEmpty()) {
                throw new IllegalArgumentException("Invalid or non-existent resident IDs: " + invalidResidentIds);
            }

            // Check if residents belong to the specified residence
            List<Long> residentsNotInResidence = participantIds.stream()
                    .filter(id -> {
                        Resident resident = residentRepository.findById(id).orElse(null);
                        return resident == null || !dto.getIdResidence().equals(resident.getResidence().getIdResidence());
                    })
                    .toList();
            if (!residentsNotInResidence.isEmpty()) {
                throw new IllegalArgumentException("Residents not in the specified residence: " + residentsNotInResidence);
            }

            final Reunion finalSavedReunion = savedReunion;
            List<Participant> participants = participantIds.stream()
                    .distinct()
                    .map(residentId -> {
                        Resident resident = residentRepository.findById(residentId)
                                .orElseThrow(() -> new RuntimeException("Resident not found: " + residentId));
                        Participant participant = new Participant();
                        ParticipantId participantId = new ParticipantId(residentId, finalSavedReunion.getIdReunion());
                        participant.setId(participantId);
                        participant.setStatus(ParticipationStatus.PENDING);
                        participant.setReunion(finalSavedReunion);
                        participant.setResident(resident);
                        logger.debug("Created Participant: residentId={}, reunionId={}, status={}", residentId, finalSavedReunion.getIdReunion(), participant.getStatus());
                        return participant;
                    })
                    .collect(Collectors.toList());

            try {
                List<Participant> savedParticipants = participantRepository.saveAll(participants);
                logger.debug("Successfully saved {} participants with residentIds: {}", savedParticipants.size(), savedParticipants.stream().map(p -> p.getId().getIdResident()).collect(Collectors.toList()));
                savedReunion.setParticipants(new HashSet<>(savedParticipants));
            } catch (Exception e) {
                logger.error("Failed to save participants: {}", e.getMessage(), e);
                throw e;
            }

            participants.forEach(participant -> {
                Notification invitation = new Notification();
                invitation.setMessage("You are invited to " + reunion.getTitre() + " on " + reunion.getDate() + " at " + (reunion.getLocation() == LocationType.ONLINE ? "online" : "presential location"));
                invitation.setDateSent(LocalDateTime.now());
                invitation.setRead(false);
                invitation.setReunion(finalSavedReunion);
                invitation.setRecipient(participant.getResident());
                notificationRepository.save(invitation);

                try {
                    byte[] pdfBytes = generateInvitationPdf(finalSavedReunion, participant.getResident());
                    sendEmailWithAttachment(participant.getResident().getEmail(), "Invitation to " + reunion.getTitre(), invitation.getMessage(), pdfBytes);
                } catch (IOException | MessagingException e) {
                    logger.error("Failed to generate or send PDF invitation to {}: {}", participant.getResident().getEmail(), e.getMessage(), e);
                }
            });
        }

        // Enhanced document handling with better error handling
        if (dto.getDocuments() != null && !dto.getDocuments().isEmpty()) {
            final Reunion finalSavedReunion = savedReunion;
            Set<Document> documents = new HashSet<>();
            
            try {
                // Ensure upload directory exists with proper error handling
                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) {
                    logger.debug("Creating upload directory: {}", uploadPath.toAbsolutePath());
                    Files.createDirectories(uploadPath);
                }
                
                for (DocumentRequestDTO docDto : dto.getDocuments()) {
                    if (docDto.getFile() != null && !docDto.getFile().isEmpty()) {
                        try {
                            // Validate file
                            if (docDto.getFile().getSize() > 10 * 1024 * 1024) { // 10MB limit
                                throw new IllegalArgumentException("File size exceeds 10MB limit: " + docDto.getFile().getOriginalFilename());
                            }

                            // Generate safe filename
                            String originalFileName = docDto.getNomFichier() != null && !docDto.getNomFichier().isEmpty() ?
                                    docDto.getNomFichier() : docDto.getFile().getOriginalFilename();
                            
                            if (originalFileName == null || originalFileName.trim().isEmpty()) {
                                originalFileName = "document_" + System.currentTimeMillis();
                            }
                            
                            // Sanitize filename to prevent directory traversal
                            String safeFileName = originalFileName.replaceAll("[^a-zA-Z0-9._-]", "_");
                            Path filePath = uploadPath.resolve(safeFileName);
                            
                            // Ensure we don't overwrite existing files
                            int counter = 1;
                            while (Files.exists(filePath)) {
                                String nameWithoutExt = safeFileName.substring(0, safeFileName.lastIndexOf('.') > 0 ? safeFileName.lastIndexOf('.') : safeFileName.length());
                                String extension = safeFileName.lastIndexOf('.') > 0 ? safeFileName.substring(safeFileName.lastIndexOf('.')) : "";
                                safeFileName = nameWithoutExt + "_" + counter + extension;
                                filePath = uploadPath.resolve(safeFileName);
                                counter++;
                            }
                            
                            docDto.getFile().transferTo(filePath.toFile());
                            logger.debug("Successfully uploaded file: {}", filePath);

                            // Create and save document entity
                            Document doc = new Document();
                            doc.setNomFichier(safeFileName);
                            doc.setType(TypeDocument.valueOf(docDto.getType() != null ? docDto.getType() : deriveTypeFromFile(docDto.getFile())));
                            doc.setUrl("/api/documents/download/" + safeFileName);
                            doc.setDateAjout(LocalDate.now());
                            doc.setCreatedBy(syndic);
                            doc.setReunion(finalSavedReunion);
                            documents.add(doc);
                            
                        } catch (IOException e) {
                            logger.error("Failed to upload document {}: {}", docDto.getNomFichier(), e.getMessage(), e);
                            throw new RuntimeException("Failed to upload document '" + docDto.getNomFichier() + "': " + e.getMessage(), e);
                        } catch (Exception e) {
                            logger.error("Unexpected error processing document {}: {}", docDto.getNomFichier(), e.getMessage(), e);
                            throw new RuntimeException("Error processing document '" + docDto.getNomFichier() + "': " + e.getMessage(), e);
                        }
                    }
                }
                
                if (!documents.isEmpty()) {
                    documentRepository.saveAll(documents);
                    savedReunion.setDocuments(documents);
                    logger.debug("Successfully saved {} documents for reunion {}", documents.size(), savedReunion.getIdReunion());
                }
                
            } catch (IOException e) {
                logger.error("Failed to create upload directory: {}", e.getMessage(), e);
                throw new RuntimeException("Failed to create upload directory: " + e.getMessage(), e);
            }
        }

        Reunion finalSavedReunion1 = savedReunion;
        savedReunion = reunionRepository.findById(savedReunion.getIdReunion())
                .orElseThrow(() -> new RuntimeException("Reunion not found after save: " + finalSavedReunion1.getIdReunion()));

        return reunionMapper.toDto(savedReunion);
    }

    // Helper method to derive type from file (optional)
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

    // Rest of the methods remain unchanged...
    @Transactional(readOnly = true)
    public List<Reunion> getAllReunions() {
        logger.debug("Fetching all reunions with associated data using optimized query");
        List<Reunion> reunions = reunionRepository.findAllWithAssociations();
        logger.debug("Successfully loaded {} reunions with associated data", reunions.size());
        return reunions;
    }

    @Transactional(readOnly = true)
    public Reunion getReunionById(Long idReunion) {
        logger.debug("Fetching reunion {} with associated data using optimized query", idReunion);
        Reunion reunion = reunionRepository.findByIdWithAssociations(idReunion)
                .orElseThrow(() -> new RuntimeException("Reunion not found: " + idReunion));
        logger.debug("Successfully loaded reunion {} with associated data", idReunion);
        return reunion;
    }

    @Transactional(readOnly = true)
    public List<Reunion> getUpcomingReunions() {
        logger.debug("Fetching upcoming reunions with associated data using optimized query");
        List<Reunion> reunions = reunionRepository.findUpcomingWithAssociations(LocalDate.now());
        logger.debug("Successfully loaded {} upcoming reunions with associated data", reunions.size());
        return reunions;
    }

    @Transactional(readOnly = true)
    public List<Reunion> getReunionsBySyndicId(Long syndicId) {
        logger.debug("Fetching reunions for syndic {} with associated data using optimized query", syndicId);
        List<Reunion> reunions = reunionRepository.findBySyndicIdWithAssociations(syndicId);
        logger.debug("Successfully loaded {} reunions for syndic {} with associated data", reunions.size(), syndicId);
        return reunions;
    }

    @Transactional
    public Reunion updateReunion(Long idReunion, ReunionRequestDTO dto) {
        Reunion reunion = reunionRepository.findById(idReunion)
                .orElseThrow(() -> new RuntimeException("Reunion not found: " + idReunion));
        reunion.setTitre(dto.getTitre());
        reunion.setDate(dto.getDate());
        reunion.setOrdreDuJour(dto.getOrdreDuJour());
        reunion.setAllowResidentAgenda(dto.isAllowResidentAgenda());
        reunion.setMinutes(dto.getMinutes());
        reunion.setLocation(dto.getLocation());
        return reunionRepository.save(reunion);
    }

    public void deleteReunion(Long idReunion) {
        reunionRepository.deleteById(idReunion);
    }

    @Transactional
    public AgendaItem addAgendaItem(Long idReunion, String description, Long idResident, boolean isSyndic) {
        logger.debug("Adding agenda item to reunion {} with description: {}, proposed by syndic: {}", idReunion, description, isSyndic);

        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be null or empty");
        }

        Reunion reunion = getReunionById(idReunion);
        if (reunion == null) {
            throw new RuntimeException("Reunion not found: " + idReunion);
        }

        // If syndic, override proposedByResident and idResident
        boolean proposedByResident = !isSyndic;
        Resident resident = null;
        if (!isSyndic && idResident != null) {
            // Validate resident exists
            residentRepository.findById(idResident)
                    .orElseThrow(() -> new RuntimeException("Resident not found: " + idResident));
            // Validate participant exists
            participantRepository.findById(new ParticipantId(idResident, idReunion))
                    .orElseThrow(() -> new RuntimeException("Resident " + idResident + " is not a participant in reunion " + idReunion));
        }

        AgendaItem agendaItem = new AgendaItem();
        agendaItem.setDescription(description.trim());
        agendaItem.setProposedByResident(proposedByResident);
        agendaItem.setReunion(reunion);
        agendaItem.setResident(resident); // Will be null for syndic

        AgendaItem savedAgendaItem = agendaItemRepository.save(agendaItem);
        logger.debug("Successfully added agenda item with ID: {} to reunion {}", savedAgendaItem.getIdAgendaItem(), idReunion);

        return savedAgendaItem;
    }

    @Transactional
    public void updateParticipantStatus(Long idReunion, Long idResident, ParticipationStatus status) {
        Participant participant = participantRepository.findById(new ParticipantId(idResident, idReunion))
                .orElseThrow(() -> new RuntimeException("Participant not found"));
        participant.setStatus(status);
        participantRepository.save(participant);
    }

    @Transactional
    public Resolution createResolution(Long idReunion, ResolutionRequestDTO dto) {
        logger.debug("Creating resolution for reunion {} with titre: {}", idReunion, dto.getTitre());
        if (dto.getTitre() == null || dto.getTitre().trim().isEmpty()) {
            throw new ValidationException("Resolution titre cannot be null or empty");
        }
        if (dto.getDescription() == null) {
            throw new ValidationException("Resolution description cannot be null");
        }

        Reunion reunion = getReunionById(idReunion);
        Resolution resolution = new Resolution(dto.getTitre().trim(), dto.getDescription(), reunion, dto.getVoteDeadline());
        Resolution savedResolution = resolutionRepository.save(resolution);
        logger.debug("Created resolution with ID: {} for reunion {}", savedResolution.getIdResolution(), idReunion);
        return savedResolution;
    }

    @Transactional
    public Vote castVote(Long idResident, Long idResolution, Choix choix) {
        logger.debug("Casting vote for resident {} on resolution {}", idResident, idResolution);
        if (choix == null) {
            throw new IllegalArgumentException("Vote choice cannot be null");
        }

        Resolution resolution = resolutionRepository.findById(idResolution)
                .orElseThrow(() -> new IllegalArgumentException("Resolution not found: " + idResolution));
        if (resolution.getVoteDeadline() != null && LocalDateTime.now().isAfter(resolution.getVoteDeadline())) {
            throw new IllegalStateException("Voting period has ended for this resolution");
        }

        Resident resident = residentRepository.findById(idResident)
                .orElseThrow(() -> new IllegalArgumentException("Resident not found: " + idResident));
        // Validate participant exists
        participantRepository.findById(new ParticipantId(idResident, resolution.getReunion().getIdReunion()))
                .orElseThrow(() -> new IllegalArgumentException("Resident " + idResident + " is not a participant in this reunion"));

        Vote vote = new Vote(idResident, idResolution, choix, LocalDate.now());
        vote.setResident(resident);
        vote.setResolution(resolution);
        Vote savedVote = voteRepository.save(vote);
        logger.debug("Cast vote with ID: resident={}, resolution={}", idResident, idResolution);
        return savedVote;
    }

    @Transactional
    public Notification sendNotification(Long idReunion, Long idResident, String message) {
        Reunion reunion = getReunionById(idReunion);
        Resident resident = residentRepository.findById(idResident)
                .orElseThrow(() -> new RuntimeException("Resident not found: " + idResident));
        Notification notification = new Notification();
        notification.setMessage(message);
        notification.setDateSent(LocalDateTime.now());
        notification.setRead(false);
        notification.setReunion(reunion);
        notification.setRecipient(resident);
        return notificationRepository.save(notification);
    }

    @Transactional
    public CompteRendu createCompteRendu(Long idReunion, String content, String decisions) {
        logger.debug("Creating compte rendu for reunion {}", idReunion);
        Reunion reunion = getReunionById(idReunion);
        if (reunion == null) {
            throw new IllegalArgumentException("Reunion not found: " + idReunion);
        }
        CompteRendu compteRendu = new CompteRendu(reunion, content, decisions);
        CompteRendu savedCompteRendu = compteRenduRepository.save(compteRendu);
        logger.debug("Created compte rendu with ID: {}", savedCompteRendu.getIdCompteRendu());
        return savedCompteRendu;
    }

    @Transactional
    public CompteRendu signCompteRendu(Long idReunion, Long idCompteRendu, Authentication authentication) {
        logger.debug("Signing compte rendu {} for reunion {}", idCompteRendu, idReunion);
        CompteRendu compteRendu = compteRenduRepository.findById(idCompteRendu)
                .orElseThrow(() -> new IllegalArgumentException("Compte rendu not found: " + idCompteRendu));
        if (!compteRendu.getReunion().getIdReunion().equals(idReunion)) {
            throw new IllegalArgumentException("Compte rendu does not belong to the specified reunion");
        }
        if (compteRendu.isSigned()) {
            throw new IllegalStateException("Compte rendu is already signed");
        }
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new SecurityException("Authentication required to sign compte rendu");
        }
        compteRendu.setSigned(true);
        return compteRenduRepository.save(compteRendu);
    }

    @Transactional(readOnly = true)
    public Map<String, Long> getVoteResults(Long idReunion) {
        logger.debug("Retrieving vote results for reunion {}", idReunion);
        List<Vote> votes = voteRepository.findByReunionId(idReunion);
        Map<String, Long> results = votes.stream()
                .collect(Collectors.groupingBy(
                        vote -> vote.getChoix().name(),
                        Collectors.counting()
                ));
        logger.debug("Vote results for reunion {}: {}", idReunion, results);
        return results;
    }

    @Transactional(readOnly = true)
    public Map<String, Long> getVoteResultsByResolution(Long idResolution) {
        logger.debug("Retrieving vote results for resolution {}", idResolution);
        List<Vote> votes = voteRepository.findByIdResolution(idResolution);
        return votes.stream()
                .collect(Collectors.groupingBy(
                        vote -> vote.getChoix().name(),
                        Collectors.counting()
                ));
    }

    @Transactional(readOnly = true)
    public byte[] generateMinutesPdf(Long idReunion) throws IOException {
        logger.debug("Generating PDF minutes for reunion {}", idReunion);
        Reunion reunion = getReunionById(idReunion);
        if (reunion == null) {
            throw new IllegalArgumentException("Reunion not found: " + idReunion);
        }

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
            // Header
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 18);
            contentStream.beginText();
            contentStream.newLineAtOffset(50, 750);
            contentStream.showText("MEETING MINUTES");
            contentStream.newLineAtOffset(0, -30);
            
            // Basic Information
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 14);
            contentStream.showText("Meeting Details");
            contentStream.newLineAtOffset(0, -20);
            contentStream.setFont(PDType1Font.HELVETICA, 12);
            contentStream.showText("Title: " + reunion.getTitre());
            contentStream.newLineAtOffset(0, -15);
            contentStream.showText("Date: " + reunion.getDate().toString());
            contentStream.newLineAtOffset(0, -15);
            contentStream.showText("Location: " + (reunion.getLocation() == LocationType.ONLINE ? "Online" : "Presential"));
            contentStream.newLineAtOffset(0, -15);
            contentStream.showText("Status: " + reunion.getStatus().name());
            contentStream.newLineAtOffset(0, -15);
            if (reunion.getOrdreDuJour() != null && !reunion.getOrdreDuJour().trim().isEmpty()) {
                contentStream.showText("Order of the Day: " + reunion.getOrdreDuJour());
                contentStream.newLineAtOffset(0, -15);
            }
            contentStream.newLineAtOffset(0, -10);

            // Participants Section
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 14);
            contentStream.showText("Participants");
            contentStream.newLineAtOffset(0, -20);
            contentStream.setFont(PDType1Font.HELVETICA, 12);
            
            if (reunion.getParticipants() != null && !reunion.getParticipants().isEmpty()) {
                reunion.getParticipants().forEach(participant -> {
                    try {
                        String residentName = participant.getResident() != null ? 
                            participant.getResident().getNom() + " " + participant.getResident().getPrenom() : "Unknown";
                        contentStream.showText("• " + residentName + " - Status: " + participant.getStatus().name());
                        contentStream.newLineAtOffset(0, -15);
                    } catch (IOException e) {
                        logger.error("Error adding participant to PDF: {}", e.getMessage(), e);
                    }
                });
            } else {
                contentStream.showText("No participants registered");
                contentStream.newLineAtOffset(0, -15);
            }
            contentStream.newLineAtOffset(0, -10);

            // Agenda Items Section
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 14);
            contentStream.showText("Agenda Items");
            contentStream.newLineAtOffset(0, -20);
            contentStream.setFont(PDType1Font.HELVETICA, 12);
            
            if (reunion.getAgendaItems() != null && !reunion.getAgendaItems().isEmpty()) {
                reunion.getAgendaItems().forEach(agendaItem -> {
                    try {
                        String proposer = agendaItem.isProposedByResident() ? " (Proposed by Resident)" : " (Proposed by Syndic)";
                        contentStream.showText("• " + agendaItem.getDescription() + proposer);
                        contentStream.newLineAtOffset(0, -15);
                    } catch (IOException e) {
                        logger.error("Error adding agenda item to PDF: {}", e.getMessage(), e);
                    }
                });
            } else {
                contentStream.showText("No agenda items");
                contentStream.newLineAtOffset(0, -15);
            }
            contentStream.newLineAtOffset(0, -10);

            // Resolutions Section
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 14);
            contentStream.showText("Resolutions");
            contentStream.newLineAtOffset(0, -20);
            contentStream.setFont(PDType1Font.HELVETICA, 12);
            
            if (reunion.getResolutions() != null && !reunion.getResolutions().isEmpty()) {
                reunion.getResolutions().forEach(resolution -> {
                    try {
                        contentStream.showText("• " + resolution.getTitre());
                        contentStream.newLineAtOffset(0, -15);
                        contentStream.showText("  Description: " + resolution.getDescription());
                        contentStream.newLineAtOffset(0, -15);
                        String outcome = resolution.getOutcome() != null ? resolution.getOutcome().name() : "Pending Vote";
                        contentStream.showText("  Status: " + outcome);
                        contentStream.newLineAtOffset(0, -15);
                        
                        // Add vote results if available
                        Map<String, Long> voteResults = getVoteResultsByResolution(resolution.getIdResolution());
                        if (voteResults != null && !voteResults.isEmpty()) {
                            contentStream.showText("  Vote Results: ");
                            for (Map.Entry<String, Long> entry : voteResults.entrySet()) {
                                contentStream.showText(entry.getKey() + ": " + entry.getValue() + " ");
                            }
                        }
                        contentStream.newLineAtOffset(0, -20);
                    } catch (IOException e) {
                        logger.error("Error adding resolution to PDF: {}", e.getMessage(), e);
                    }
                });
            } else {
                contentStream.showText("No resolutions");
                contentStream.newLineAtOffset(0, -15);
            }

            // Meeting Minutes/Notes Section
            if (reunion.getMinutes() != null && !reunion.getMinutes().trim().isEmpty()) {
                contentStream.newLineAtOffset(0, -10);
                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 14);
                contentStream.showText("Meeting Notes");
                contentStream.newLineAtOffset(0, -20);
                contentStream.setFont(PDType1Font.HELVETICA, 12);
                contentStream.showText(reunion.getMinutes());
            }

            contentStream.endText();
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.save(out);
            return out.toByteArray();
        }
    }

    private byte[] generateInvitationPdf(Reunion reunion, Resident resident) throws IOException {
        logger.debug("Generating PDF invitation for reunion {} for resident {}", reunion.getIdReunion(), resident.getId());
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 14);
            contentStream.beginText();
            contentStream.newLineAtOffset(50, 750);
            contentStream.showText("Meeting Invitation");
            contentStream.newLineAtOffset(0, -20);
            contentStream.setFont(PDType1Font.HELVETICA, 12);
            contentStream.showText("Dear " + resident.getNom() + ",");
            contentStream.newLineAtOffset(0, -20);
            contentStream.showText("You are invited to: " + reunion.getTitre());
            contentStream.newLineAtOffset(0, -15);
            contentStream.showText("Date: " + reunion.getDate().toString());
            contentStream.newLineAtOffset(0, -15);
            contentStream.showText("Location: " + (reunion.getLocation() == LocationType.ONLINE ? "Online" : "Presential"));
            contentStream.newLineAtOffset(0, -15);
            contentStream.showText("Please confirm your attendance.");
            contentStream.endText();
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.save(out);
            return out.toByteArray();
        }
    }

    @Transactional(readOnly = true)
    public List<Reunion> getReunionsByResidentId(Long residentId) {
        logger.debug("Fetching CONFIRMED reunions for resident {} with associated data", residentId);
        
        // Only return confirmed reunions (accepted invitations)
        return getConfirmedReunions(residentId);
    }

    @Transactional(readOnly = true)
    public List<Notification> getNotificationsByResidentId(Long residentId) {
        return notificationRepository.findByRecipientId(residentId);
    }

    @Transactional(readOnly = true)
    public Page<Resolution> getResolutionsByResidentId(Long residentId, Pageable pageable) {
        Resident resident = residentRepository.findById(residentId)
                .orElseThrow(() -> new RuntimeException("Resident not found: " + residentId));
        logger.debug("Resident found: {}", resident.getId());

        List<Participant> participations = participantRepository.findByIdIdResident(residentId);
        logger.debug("Found {} participations for residentId: {}", participations.size(), residentId);
        if (participations.isEmpty()) {
            logger.warn("No participations found for residentId: {}", residentId);
            return Page.empty();
        }

        List<Long> reunionIds = participations.stream()
                .map(participant -> {
                    Long idReunion = participant.getId().getIdReunion();
                    logger.debug("Participant reunionId: {}", idReunion);
                    return idReunion;
                })
                .collect(Collectors.toList());
        logger.debug("Derived reunionIds for residentId {}: {}", residentId, reunionIds);
        if (reunionIds.isEmpty()) {
            logger.warn("No reunionIds derived for residentId: {}", residentId);
            return Page.empty();
        }

        Page<Resolution> resolutions = resolutionRepository.findByReunionIdIn(reunionIds, pageable);
        logger.debug("Found {} resolutions for reunionIds: {} (page {}, size {})",
                resolutions.getNumberOfElements(), reunionIds, pageable.getPageNumber(), pageable.getPageSize());
        return resolutions;
    }

    private void sendEmailWithAttachment(String to, String subject, String text, byte[] pdfBytes) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(text, true); // true enables HTML if needed
        helper.addAttachment("invitation.pdf", new jakarta.mail.util.ByteArrayDataSource(pdfBytes, "application/pdf"));
        mailSender.send(message);
        logger.debug("Email with attachment sent successfully to {}", to);
    }

    @Transactional(readOnly = true)
    public Vote getUserVote(Long idResident, Long idResolution) {
        logger.debug("Checking vote for resident {} on resolution {}", idResident, idResolution);
        return voteRepository.findByIdResidentAndIdResolution(idResident, idResolution)
                .orElse(null); // Returns null if no vote is found
    }

    // Invitation management methods
    @Transactional
    public void acceptInvitation(Long idReunion, Long idResident) {
        logger.debug("Resident {} accepting invitation for reunion {}", idResident, idReunion);
        
        Participant participant = participantRepository.findById(new ParticipantId(idResident, idReunion))
                .orElseThrow(() -> new RuntimeException("Invitation not found for resident " + idResident + " and reunion " + idReunion));
        
        if (participant.getStatus() != ParticipationStatus.PENDING) {
            throw new IllegalStateException("Invitation has already been responded to");
        }
        
        participant.setStatus(ParticipationStatus.CONFIRMED);
        participantRepository.save(participant);
        
        logger.debug("Successfully accepted invitation for resident {} in reunion {}", idResident, idReunion);
    }
    
    @Transactional
    public void declineInvitation(Long idReunion, Long idResident) {
        logger.debug("Resident {} declining invitation for reunion {}", idResident, idReunion);
        
        Participant participant = participantRepository.findById(new ParticipantId(idResident, idReunion))
                .orElseThrow(() -> new RuntimeException("Invitation not found for resident " + idResident + " and reunion " + idReunion));
        
        if (participant.getStatus() != ParticipationStatus.PENDING) {
            throw new IllegalStateException("Invitation has already been responded to");
        }
        
        // Remove participant from reunion (decline = remove)
        participantRepository.delete(participant);
        
        logger.debug("Successfully declined invitation for resident {} in reunion {} (participant removed)", idResident, idReunion);
    }
    
    @Transactional(readOnly = true)
    public List<Reunion> getPendingInvitations(Long residentId) {
        logger.debug("Fetching pending invitations for resident {}", residentId);
        
        // Find all pending participations for this resident
        List<Participant> pendingParticipations = participantRepository.findByResidentIdAndStatusWithReunion(residentId, ParticipationStatus.PENDING);
        
        // Get the reunion IDs and fetch full reunion data with associations
        List<Long> reunionIds = pendingParticipations.stream()
                .map(p -> p.getReunion().getIdReunion())
                .distinct()
                .collect(Collectors.toList());
        
        List<Reunion> pendingReunions = reunionIds.stream()
                .map(reunionId -> reunionRepository.findByIdWithAssociations(reunionId)
                        .orElseThrow(() -> new RuntimeException("Reunion not found: " + reunionId)))
                .collect(Collectors.toList());
        
        logger.debug("Found {} pending invitations for resident {}", pendingReunions.size(), residentId);
        return pendingReunions;
    }
    
    @Transactional(readOnly = true)
    public List<Reunion> getConfirmedReunions(Long residentId) {
        logger.debug("Fetching confirmed reunions for resident {}", residentId);
        
        // Find all confirmed participations for this resident
        List<Participant> confirmedParticipations = participantRepository.findByResidentIdAndStatusWithReunion(residentId, ParticipationStatus.CONFIRMED);
        
        // Get the reunion IDs and fetch full reunion data with associations
        List<Long> reunionIds = confirmedParticipations.stream()
                .map(p -> p.getReunion().getIdReunion())
                .distinct()
                .collect(Collectors.toList());
        
        List<Reunion> confirmedReunions = reunionIds.stream()
                .map(reunionId -> reunionRepository.findByIdWithAssociations(reunionId)
                        .orElseThrow(() -> new RuntimeException("Reunion not found: " + reunionId)))
                .collect(Collectors.toList());
        
        logger.debug("Found {} confirmed reunions for resident {}", confirmedReunions.size(), residentId);
        return confirmedReunions;
    }
}