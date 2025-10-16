// com.blackwindow.syndic.mapper.SyndicMapper.java
package com.blackwindow.syndic.mapper;

import com.blackwindow.syndic.dto.SyndicRequestDTO;
import com.blackwindow.syndic.dto.SyndicResponseDTO;
import com.blackwindow.syndic.entities.Syndic;

public class SyndicMapper {

    public static Syndic toEntity(SyndicRequestDTO dto) {
        Syndic syndic = new Syndic();
        syndic.setNom(dto.getNom());
        syndic.setPrenom(dto.getPrenom());
        syndic.setEmail(dto.getEmail());
        syndic.setMotDePasse(dto.getMotDePasse());
        syndic.setTelephone(dto.getTelephone());
        return syndic;
    }

    public static SyndicResponseDTO toDto(Syndic syndic) {
        SyndicResponseDTO dto = new SyndicResponseDTO();
        dto.setId(syndic.getId());
        dto.setNom(syndic.getNom());
        dto.setPrenom(syndic.getPrenom());
        dto.setEmail(syndic.getEmail());
        dto.setTelephone(syndic.getTelephone());
        dto.setRole("syndic"); // Définit explicitement le rôle
        return dto;
    }
}