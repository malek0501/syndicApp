package com.blackwindow.syndic.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.blackwindow.syndic.entities.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    // Existing method
    List<Notification> findByRecipientId(Long residentId);

    // New method to filter notifications by resident's participated reunions
    @Query("SELECT n FROM Notification n WHERE n.recipient.id = :residentId AND n.reunion.idReunion IN " +
            "(SELECT p.id.idReunion FROM Participant p WHERE p.id.idResident = :residentId)")
    List<Notification> findByResidentAndParticipatedReunions(@Param("residentId") Long residentId);
    
    @Modifying
    void deleteByRecipientId(Long residentId);
}