// src/main/java/com/blackwindow/syndic/repositories/ParticipantRepository.java
package com.blackwindow.syndic.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.blackwindow.syndic.entities.Participant;
import com.blackwindow.syndic.entities.ParticipantId;
import com.blackwindow.syndic.entities.ParticipationStatus;

public interface ParticipantRepository extends JpaRepository<Participant, ParticipantId> {
    List<Participant> findByIdIdResident(Long residentId);
    
    // Find participants by resident ID and status
    List<Participant> findByIdIdResidentAndStatus(Long residentId, ParticipationStatus status);
    
    // Find participants with reunion data for invitations
    @Query("SELECT p FROM Participant p " +
           "JOIN FETCH p.reunion r " +
           "WHERE p.id.idResident = :residentId AND p.status = :status " +
           "ORDER BY r.date ASC")
    List<Participant> findByResidentIdAndStatusWithReunion(@Param("residentId") Long residentId, 
                                                          @Param("status") ParticipationStatus status);
    
    @Modifying
    @Query("DELETE FROM Participant p WHERE p.id.idResident = :residentId")
    void deleteByResidentId(@Param("residentId") Long residentId);
}