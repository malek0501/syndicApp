// src/main/java/com/blackwindow/syndic/dto/NotificationRequestDTO.java
package com.blackwindow.syndic.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Data

public class NotificationRequestDTO {
    private String message;
    private Long idReunion;
    private Long idResident; // Recipient
    private boolean isRead; // Optional for manual updates
}