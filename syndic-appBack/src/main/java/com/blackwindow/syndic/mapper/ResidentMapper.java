// com.blackwindow.syndic.mapper.ResidentMapper.java
package com.blackwindow.syndic.mapper;

import com.blackwindow.syndic.dto.ResidenceDTO;
import com.blackwindow.syndic.dto.ResidentRequestDTO;
import com.blackwindow.syndic.dto.ResidentResponseDTO;
import com.blackwindow.syndic.entities.Resident;
import com.blackwindow.syndic.entities.Residence;
import com.blackwindow.syndic.mapper.SyndicMapper;

public class ResidentMapper {

    public static Resident toEntity(ResidentRequestDTO dto, Residence residence) {
        Resident resident = new Resident();
        resident.setNom(dto.getNom());
        resident.setPrenom(dto.getPrenom());
        resident.setEmail(dto.getEmail());
        resident.setMotDePasse(dto.getMotDePasse());
        resident.setAppartement(dto.getAppartement());
        resident.setTelephone(dto.getTelephone());
        resident.setResidence(residence);
        resident.setResidenceId(null);
        return resident;
    }

    public static ResidentResponseDTO toDto(Resident resident) {
        ResidentResponseDTO dto = new ResidentResponseDTO();
        dto.setId(resident.getId());
        dto.setNom(resident.getNom());
        dto.setPrenom(resident.getPrenom());
        dto.setEmail(resident.getEmail());
        dto.setAppartement(resident.getAppartement());
        dto.setTelephone(resident.getTelephone());
        dto.setApproved(resident.isApproved());

        ResidenceDTO resDto = new ResidenceDTO();
        Residence r = resident.getResidence();
        if (r != null) {
            resDto.setIdResidence(r.getIdResidence());
            resDto.setNom(r.getNom());
            resDto.setAdresse(r.getAdresse());
            resDto.setVille(r.getVille());
            resDto.setNbAppartements(r.getNbAppartements());
            // Mapper le Syndic s'il existe
            if (r.getSyndic() != null) {
                resDto.setSyndic(SyndicMapper.toDto(r.getSyndic()));
            }
        }
        dto.setResidence(resDto);
        dto.setRole("resident"); // Déjà correct
        return dto;
    }
}