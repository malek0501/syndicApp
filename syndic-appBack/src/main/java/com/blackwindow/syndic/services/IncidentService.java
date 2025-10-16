package com.blackwindow.syndic.services;

import com.blackwindow.syndic.dto.IncidentRequestDTO;
import com.blackwindow.syndic.dto.IncidentResponseDTO;
import com.blackwindow.syndic.dto.IncidentStatusUpdateDTO;
import com.blackwindow.syndic.entities.EtatIncident;
import com.blackwindow.syndic.entities.Incident;
import com.blackwindow.syndic.entities.Resident;
import com.blackwindow.syndic.mapper.IncidentMapper;
import com.blackwindow.syndic.repositories.IncidentRepository;
import com.blackwindow.syndic.repositories.ResidentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class IncidentService {

    private static final Logger logger = LoggerFactory.getLogger(IncidentService.class);

    @Autowired
    private IncidentRepository incidentRepository;

    @Autowired
    private ResidentRepository residentRepository;

    @Transactional
    public IncidentResponseDTO createIncident(IncidentRequestDTO incidentDTO, Long residentId) {
        logger.debug("Creating incident for resident ID: {}", residentId);
        
        Resident resident = residentRepository.findById(residentId)
                .orElseThrow(() -> new RuntimeException("Resident not found with ID: " + residentId));

        if (!resident.isApproved()) {
            throw new RuntimeException("Only approved residents can create incidents");
        }

        Incident incident = IncidentMapper.toEntity(incidentDTO, resident);
        incident = incidentRepository.save(incident);
        
        logger.info("Incident created successfully with ID: {} for resident: {}", 
                   incident.getIdIncident(), residentId);
        
        return IncidentMapper.toResponseDTO(incident);
    }

    @Transactional(readOnly = true)
    public List<IncidentResponseDTO> getIncidentsByResident(Long residentId) {
        logger.debug("Fetching incidents for resident ID: {}", residentId);
        
        List<Incident> incidents = incidentRepository.findByResidentId(residentId);
        return incidents.stream()
                .map(IncidentMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<IncidentResponseDTO> getIncidentsBySyndic(Long syndicId) {
        logger.debug("Fetching incidents for syndic ID: {}", syndicId);
        
        List<Incident> incidents = incidentRepository.findBySyndicId(syndicId);
        return incidents.stream()
                .map(IncidentMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<IncidentResponseDTO> getIncidentsByResidence(Long residenceId) {
        logger.debug("Fetching incidents for residence ID: {}", residenceId);
        
        List<Incident> incidents = incidentRepository.findByResidenceId(residenceId);
        return incidents.stream()
                .map(IncidentMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public IncidentResponseDTO getIncidentById(Long incidentId) {
        logger.debug("Fetching incident with ID: {}", incidentId);
        
        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new RuntimeException("Incident not found with ID: " + incidentId));
        
        return IncidentMapper.toResponseDTO(incident);
    }

    @Transactional
    public IncidentResponseDTO updateIncidentStatus(Long incidentId, IncidentStatusUpdateDTO statusDTO, Long syndicId) {
        logger.debug("Updating incident status for ID: {} to {}", incidentId, statusDTO.getEtat());
        
        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new RuntimeException("Incident not found with ID: " + incidentId));

        // Verify that the syndic manages the residence where the incident was reported
        if (!incident.getResident().getResidence().getSyndic().getId().equals(syndicId)) {
            throw new RuntimeException("Unauthorized: You can only update incidents from your managed residences");
        }

        incident.setEtat(statusDTO.getEtat());
        incident = incidentRepository.save(incident);
        
        logger.info("Incident status updated successfully for ID: {} to {}", 
                   incidentId, statusDTO.getEtat());
        
        return IncidentMapper.toResponseDTO(incident);
    }

    @Transactional
    public IncidentResponseDTO updateIncident(Long incidentId, IncidentRequestDTO incidentDTO, Long residentId) {
        logger.debug("Updating incident ID: {} for resident ID: {}", incidentId, residentId);
        
        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new RuntimeException("Incident not found with ID: " + incidentId));

        // Verify that the resident owns this incident
        if (!incident.getResident().getId().equals(residentId)) {
            throw new RuntimeException("Unauthorized: You can only update your own incidents");
        }

        // Only allow updates if incident is still pending
        if (incident.getEtat() != EtatIncident.EN_ATTENTE) {
            throw new RuntimeException("Cannot update incident that is no longer pending");
        }

        IncidentMapper.updateEntityFromDTO(incident, incidentDTO);
        incident = incidentRepository.save(incident);
        
        logger.info("Incident updated successfully with ID: {}", incidentId);
        
        return IncidentMapper.toResponseDTO(incident);
    }

    @Transactional
    public void deleteIncident(Long incidentId, Long residentId) {
        logger.debug("Deleting incident ID: {} for resident ID: {}", incidentId, residentId);
        
        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new RuntimeException("Incident not found with ID: " + incidentId));

        // Verify that the resident owns this incident
        if (!incident.getResident().getId().equals(residentId)) {
            throw new RuntimeException("Unauthorized: You can only delete your own incidents");
        }

        // Only allow deletion if incident is still pending
        if (incident.getEtat() != EtatIncident.EN_ATTENTE) {
            throw new RuntimeException("Cannot delete incident that is no longer pending");
        }

        incidentRepository.delete(incident);
        logger.info("Incident deleted successfully with ID: {}", incidentId);
    }

    @Transactional(readOnly = true)
    public List<IncidentResponseDTO> getIncidentsByStatus(EtatIncident etat) {
        logger.debug("Fetching incidents with status: {}", etat);
        
        List<Incident> incidents = incidentRepository.findByEtat(etat);
        return incidents.stream()
                .map(IncidentMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Long countIncidentsByStatus(Long syndicId, EtatIncident etat) {
        logger.debug("Counting incidents for syndic ID: {} with status: {}", syndicId, etat);
        return incidentRepository.countBySyndicIdAndEtat(syndicId, etat);
    }
}