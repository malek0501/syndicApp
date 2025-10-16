// src/main/java/com/blackwindow/syndic/dto/NotificationResponseDTO.java (Unchanged)
package com.blackwindow.syndic.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Data

public class NotificationResponseDTO {
    private Long idNotification;
    private String message;
    private LocalDateTime dateSent;
    private boolean isRead;
    private Long idResident;
}