// src/main/java/com/blackwindow/syndic/mapper/AdminMapper.java
package com.blackwindow.syndic.mapper;

import com.blackwindow.syndic.dto.AdminRequestDTO;
import com.blackwindow.syndic.dto.AdminResponseDTO;
import com.blackwindow.syndic.entities.Admin;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminMapper {





    public static Admin toEntity(AdminRequestDTO dto) {
        Admin admin = new Admin();
        admin.setNom(dto.getNom());
        admin.setPrenom(dto.getPrenom());
        admin.setEmail(dto.getEmail());
        admin.setMotDePasse(dto.getMotDePasse());
        admin.setTelephone(dto.getTelephone());
        return admin;
    }

    public static AdminResponseDTO toDto(Admin admin) {
        AdminResponseDTO dto = new AdminResponseDTO();
        dto.setNom(admin.getNom());
        dto.setPrenom(admin.getPrenom());
        dto.setEmail(admin.getEmail());
        dto.setTelephone(admin.getTelephone());
        dto.setRole("admin");
        return dto;
    }
}