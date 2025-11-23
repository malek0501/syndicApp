package com.blackwindow.syndic.services;

import java.util.List;
import java.util.Optional;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.blackwindow.syndic.dto.ResidenceRequestDTO;
import com.blackwindow.syndic.entities.Residence;
import com.blackwindow.syndic.entities.Resident;
import com.blackwindow.syndic.entities.Syndic;
import com.blackwindow.syndic.repositories.ResidenceRepository;
import com.blackwindow.syndic.repositories.ResidentRepository;
import com.blackwindow.syndic.repositories.SyndicRepository;

@Service
public class ResidenceService {

    private final ResidenceRepository residenceRepository;
    private final SyndicRepository syndicRepository;
    private final ResidentRepository residentRepository;

    public ResidenceService(ResidenceRepository residenceRepository, SyndicRepository syndicRepository, ResidentRepository residentRepository) {
        this.residenceRepository = residenceRepository;
        this.syndicRepository = syndicRepository;
        this.residentRepository = residentRepository;
    }

    public Residence createResidence(Residence residence) {
        return residenceRepository.save(residence);
    }

    public Residence createResidenceWithSyndic(ResidenceRequestDTO residenceDTO) {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String email = userDetails.getUsername();
        
        Syndic syndic = null;

        // 1. Try to use the ID from DTO if provided
        if (residenceDTO.getIdSyndic() != null) {
            syndic = syndicRepository.findById(residenceDTO.getIdSyndic())
                    .orElseThrow(() -> new RuntimeException("Syndic not found with ID: " + residenceDTO.getIdSyndic()));
        } 
        // 2. If not provided, try to find Syndic by current user's email
        else {
            Optional<Syndic> currentSyndic = syndicRepository.findByEmail(email);
            if (currentSyndic.isPresent()) {
                syndic = currentSyndic.get();
            }
            // If not found (e.g. Admin), syndic remains null
        }

        Residence residence = new Residence();
        residence.setNom(residenceDTO.getNom());
        residence.setAdresse(residenceDTO.getAdresse());
        residence.setVille(residenceDTO.getVille());
        residence.setNbAppartements(residenceDTO.getNbAppartements());
        residence.setSyndic(syndic);
        return residenceRepository.save(residence);
    }

    // Nouvelle méthode pour récupérer toutes les résidences
    public List<Residence> findAllResidences() {
        return residenceRepository.findAll();
    }

    public Residence findByName(String name) {
        return residenceRepository.findByNom(name)
                .orElseThrow(() -> new RuntimeException("Residence not found with name: " + name));
    }

    public List<Residence> findResidencesBySyndicId(Long syndicId) {
        return residenceRepository.findBySyndicId(syndicId);
    }

    public List<Resident> findResidentsByResidenceId(Long id) {
        return residentRepository.findByResidenceId(id); // Ensure this method exists
    }

    public Residence getResidenceById(Long id) {
        Optional<Residence> residence = residenceRepository.findById(id);
        return residence.orElseThrow(() -> new RuntimeException("Residence not found with ID: " + id));
    }

}