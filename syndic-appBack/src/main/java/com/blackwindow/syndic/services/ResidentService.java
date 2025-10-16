package com.blackwindow.syndic.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.blackwindow.syndic.dto.AgendaItemResponseDTO;
import com.blackwindow.syndic.dto.ResidenceDTO;
import com.blackwindow.syndic.dto.ResidentResponseDTO;
import com.blackwindow.syndic.dto.VoteResponseDTO;
import com.blackwindow.syndic.entities.AgendaItem;
import com.blackwindow.syndic.entities.Resident;
import com.blackwindow.syndic.entities.Vote;
import com.blackwindow.syndic.repositories.AgendaItemRepository;
import com.blackwindow.syndic.repositories.NotificationRepository;
import com.blackwindow.syndic.repositories.ParticipantRepository;
import com.blackwindow.syndic.repositories.ResidentRepository;
import com.blackwindow.syndic.repositories.VoteRepository;

@Service
public class ResidentService {

    private static final Logger logger = LoggerFactory.getLogger(ResidentService.class);

    @Autowired
    private ResidentRepository residentRepository;
    @Autowired
    private AgendaItemRepository agendaItemRepository;
    @Autowired
    private VoteRepository voteRepository;
    @Autowired
    private ParticipantRepository participantRepository;
    @Autowired
    private NotificationRepository notificationRepository;

    public ResidentResponseDTO getResidentById(Long id) {
        Optional<Resident> residentOpt = residentRepository.findById(id);
        Resident resident = residentOpt.orElseThrow(() -> new RuntimeException("Resident not found with ID: " + id));

        ResidentResponseDTO dto = new ResidentResponseDTO();
        dto.setId(resident.getId());
        dto.setNom(resident.getNom());
        dto.setPrenom(resident.getPrenom());
        dto.setEmail(resident.getEmail());
        dto.setAppartement(resident.getAppartement());
        dto.setTelephone(resident.getTelephone());
        dto.setApproved(resident.isApproved());

        if (resident.getResidence() != null) {
            ResidenceDTO residenceDTO = new ResidenceDTO();
            residenceDTO.setIdResidence(resident.getResidence().getIdResidence());
            residenceDTO.setNom(resident.getResidence().getNom());
            residenceDTO.setAdresse(resident.getResidence().getAdresse());
            residenceDTO.setVille(resident.getResidence().getVille());
            residenceDTO.setNbAppartements(resident.getResidence().getNbAppartements());
            dto.setResidence(residenceDTO);
        }

        return dto;
    }

    public List<AgendaItemResponseDTO> getAgendaItemsByResidentId(Long residentId) {
        logger.debug("Fetching agenda items for resident ID: {}", residentId);
        Resident resident = residentRepository.findById(residentId)
                .orElseThrow(() -> new RuntimeException("Resident not found with ID: " + residentId));
        List<AgendaItem> agendaItems = agendaItemRepository.findByResidentIdAndProposedByResidentTrue(residentId);
        return agendaItems.stream()
                .map(item -> {
                    AgendaItemResponseDTO dto = new AgendaItemResponseDTO();
                    dto.setIdAgendaItem(item.getIdAgendaItem());
                    dto.setDescription(item.getDescription());
                    dto.setProposedByResident(item.isProposedByResident());
                    dto.setIdResident(resident.getId());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public List<VoteResponseDTO> getVotesByResidentId(Long residentId) {
        logger.debug("Fetching votes for resident ID: {}", residentId);
        List<Vote> votes = voteRepository.findByIdResident(residentId);
        return votes.stream()
                .map(vote -> {
                    VoteResponseDTO dto = new VoteResponseDTO();
                    dto.setIdResident(vote.getIdResident());
                    dto.setIdResolution(vote.getIdResolution());
                    dto.setDescription(vote.getResolution() != null ? vote.getResolution().getDescription() : "");
                    dto.setChoix(vote.getChoix() != null ? vote.getChoix().toString() : "");
                    dto.setDateVote(vote.getDateVote() != null ? vote.getDateVote().toString() : "");
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteUnapprovedResident(Long residentId) {
        logger.debug("Starting cascade deletion for unapproved resident ID: {}", residentId);
        
        // Verify resident exists and is not approved
        Resident resident = residentRepository.findById(residentId)
                .orElseThrow(() -> new RuntimeException("Resident not found with ID: " + residentId));
        
        if (resident.isApproved()) {
            throw new RuntimeException("Cannot delete approved resident with ID: " + residentId);
        }
        
        // Delete related entities in proper order to avoid foreign key constraint violations
        logger.debug("Deleting votes for resident ID: {}", residentId);
        voteRepository.deleteByIdResident(residentId);
        
        logger.debug("Deleting agenda items for resident ID: {}", residentId);
        agendaItemRepository.deleteByResidentId(residentId);
        
        logger.debug("Deleting participants for resident ID: {}", residentId);
        participantRepository.deleteByResidentId(residentId);
        
        logger.debug("Deleting notifications for resident ID: {}", residentId);
        notificationRepository.deleteByRecipientId(residentId);
        
        // Note: Paiement and Incident tables don't exist in database, skipping
        
        // Finally, delete the resident
        logger.debug("Deleting resident with ID: {}", residentId);
        residentRepository.delete(resident);
        
        logger.info("Successfully deleted unapproved resident with ID: {}", residentId);
    }
}