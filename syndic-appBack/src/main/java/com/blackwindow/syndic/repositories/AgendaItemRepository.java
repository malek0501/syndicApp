// src/main/java/com/blackwindow/syndic/repositories/AgendaItemRepository.java
package com.blackwindow.syndic.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import com.blackwindow.syndic.entities.AgendaItem;

public interface AgendaItemRepository extends JpaRepository<AgendaItem, Long> {
    List<AgendaItem> findByResidentIdAndProposedByResidentTrue(Long residentId);
    
    @Modifying
    void deleteByResidentId(Long residentId);
}