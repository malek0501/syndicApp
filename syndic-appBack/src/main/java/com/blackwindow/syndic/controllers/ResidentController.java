// com.blackwindow.syndic.controller.ResidentController.java
package com.blackwindow.syndic.controllers;

import com.blackwindow.syndic.dto.AgendaItemResponseDTO;
import com.blackwindow.syndic.dto.ResidentResponseDTO;
import com.blackwindow.syndic.dto.ResolutionResponseDTO;
import com.blackwindow.syndic.dto.VoteResponseDTO;
import com.blackwindow.syndic.services.ResidentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/residents")
public class ResidentController {
    @Autowired
    private ResidentService residentService;
    private static final Logger logger = LoggerFactory.getLogger(ReunionController.class);


    @GetMapping("/{id}")
    public ResponseEntity<ResidentResponseDTO> getResidentById(@PathVariable Long id) {
        ResidentResponseDTO resident = residentService.getResidentById(id);
        return ResponseEntity.ok(resident);
    }

    @GetMapping("/{residentId}/agenda-items")
    @PreAuthorize("hasRole('RESIDENT') or hasRole('SYNDIC')")
    public ResponseEntity<List<AgendaItemResponseDTO>> getAgendaItemsByResidentId(@PathVariable Long residentId) {
        logger.debug("Received request to get agenda items for resident ID: {}", residentId);
        List<AgendaItemResponseDTO> agendaItems = residentService.getAgendaItemsByResidentId(residentId);
        return ResponseEntity.ok(agendaItems);
    }


    @GetMapping("/{residentId}/votes")
    @PreAuthorize("hasRole('RESIDENT') or hasRole('SYNDIC')")
    public ResponseEntity<List<VoteResponseDTO>> getVotesByResidentId(@PathVariable Long residentId) {
        logger.debug("Received request to get votes for resident ID: {}", residentId);
        List<VoteResponseDTO> votes = residentService.getVotesByResidentId(residentId);
        return ResponseEntity.ok(votes);
    }
}