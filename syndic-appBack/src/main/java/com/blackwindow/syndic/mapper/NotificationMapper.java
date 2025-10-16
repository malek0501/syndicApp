package com.blackwindow.syndic.mapper;

import com.blackwindow.syndic.dto.NotificationRequestDTO;
import com.blackwindow.syndic.dto.NotificationResponseDTO;
import com.blackwindow.syndic.entities.Notification;
import com.blackwindow.syndic.repositories.ResidentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class NotificationMapper {

    @Autowired
    private ResidentRepository residentRepository;

    public Notification toEntity(NotificationRequestDTO dto) {
        Notification notification = new Notification();
        notification.setMessage(dto.getMessage());
        notification.setDateSent(LocalDateTime.now()); // Default to current time
        notification.setRead(dto.isRead()); // Use provided isRead
        // Reunion and Recipient are set in the service layer
        return notification;
    }

    public NotificationResponseDTO toDto(Notification notification) {
        NotificationResponseDTO dto = new NotificationResponseDTO();
        dto.setIdNotification(notification.getIdNotification());
        dto.setMessage(notification.getMessage());
        dto.setDateSent(notification.getDateSent());
        dto.setRead(notification.isRead());
        dto.setIdResident(notification.getRecipient() != null ? notification.getRecipient().getId() : null);
        return dto;
    }
}