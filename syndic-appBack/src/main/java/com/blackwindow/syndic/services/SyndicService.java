package com.blackwindow.syndic.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.blackwindow.syndic.dto.SyndicDetailDTO;
import com.blackwindow.syndic.dto.SyndicResponseDTO;
import com.blackwindow.syndic.entities.Residence;
import com.blackwindow.syndic.entities.Syndic;
import com.blackwindow.syndic.repositories.ResidenceRepository;
import com.blackwindow.syndic.repositories.SyndicRepository;

@Service
public class SyndicService {
    
    private final SyndicRepository syndicRepository;
    private final ResidenceRepository residenceRepository;
    
    public SyndicService(SyndicRepository syndicRepository, ResidenceRepository residenceRepository) {
        this.syndicRepository = syndicRepository;
        this.residenceRepository = residenceRepository;
    }
    
    public List<SyndicResponseDTO> getAllSyndics() {
        return syndicRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<SyndicResponseDTO> searchSyndicsByName(String name) {
        return syndicRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(name, name)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Page<SyndicResponseDTO> getAllSyndics(Pageable pageable) {
        return syndicRepository.findAll(pageable)
                .map(this::convertToDTO);
    }
    
    public Page<SyndicResponseDTO> searchSyndicsByName(String name, Pageable pageable) {
        return syndicRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(name, name, pageable)
                .map(this::convertToDTO);
    }
    
    public boolean deleteSyndic(Long id) {
        Optional<Syndic> syndic = syndicRepository.findById(id);
        if (syndic.isPresent()) {
            syndicRepository.deleteById(id);
            return true;
        }
        return false;
    }
    
    public Optional<SyndicResponseDTO> getSyndicById(Long id) {
        return syndicRepository.findById(id)
                .map(this::convertToDTO);
    }
    
    public Optional<SyndicDetailDTO> getSyndicDetailById(Long id) {
        return syndicRepository.findById(id)
                .map(this::convertToDetailDTO);
    }
    
    private SyndicResponseDTO convertToDTO(Syndic syndic) {
        SyndicResponseDTO dto = new SyndicResponseDTO();
        dto.setId(syndic.getId());
        dto.setNom(syndic.getNom());
        dto.setPrenom(syndic.getPrenom());
        dto.setEmail(syndic.getEmail());
        dto.setTelephone(syndic.getTelephone());
        dto.setRole("syndic");
        return dto;
    }
    
    private SyndicDetailDTO convertToDetailDTO(Syndic syndic) {
        SyndicDetailDTO dto = new SyndicDetailDTO();
        dto.setId(syndic.getId());
        dto.setNom(syndic.getNom());
        dto.setPrenom(syndic.getPrenom());
        dto.setEmail(syndic.getEmail());
        dto.setTelephone(syndic.getTelephone());
        dto.setRole("syndic");
        
        // Get residences managed by this syndic
        List<Residence> residences = residenceRepository.findBySyndicId(syndic.getId());
        
        List<SyndicDetailDTO.ResidenceSimpleDTO> residenceDTOs = residences.stream()
                .map(residence -> {
                    SyndicDetailDTO.ResidenceSimpleDTO residenceDTO = new SyndicDetailDTO.ResidenceSimpleDTO();
                    residenceDTO.setIdResidence(residence.getIdResidence());
                    residenceDTO.setNom(residence.getNom());
                    residenceDTO.setAdresse(residence.getAdresse());
                    residenceDTO.setVille(residence.getVille());
                    residenceDTO.setNbAppartements(residence.getNbAppartements());
                    return residenceDTO;
                })
                .collect(Collectors.toList());
        
        dto.setResidences(residenceDTOs);
        dto.setTotalResidences(residences.size());
        dto.setTotalAppartements(residences.stream()
                .mapToInt(r -> r.getNbAppartements() != null ? r.getNbAppartements() : 0)
                .sum());
        
        return dto;
    }
}