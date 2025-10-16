package com.blackwindow.syndic.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.blackwindow.syndic.dto.SyndicDetailDTO;
import com.blackwindow.syndic.dto.SyndicResponseDTO;
import com.blackwindow.syndic.repositories.SyndicRepository;
import com.blackwindow.syndic.services.SyndicService;

@RestController
@RequestMapping("/api/syndics")
public class SyndicController {
    
    private final SyndicRepository syndicRepository;
    private final SyndicService syndicService;

    public SyndicController(SyndicRepository syndicRepository, SyndicService syndicService) {
        this.syndicRepository = syndicRepository;
        this.syndicService = syndicService;
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> getSyndicCount() {
        long count = syndicRepository.count();
        Map<String, Long> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SyndicResponseDTO>> getAllSyndics(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "nom") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") 
            ? Sort.by(sortBy).descending() 
            : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        List<SyndicResponseDTO> syndics;
        if (search != null && !search.trim().isEmpty()) {
            Page<SyndicResponseDTO> syndicPage = syndicService.searchSyndicsByName(search.trim(), pageable);
            syndics = syndicPage.getContent();
        } else {
            Page<SyndicResponseDTO> syndicPage = syndicService.getAllSyndics(pageable);
            syndics = syndicPage.getContent();
        }
        
        return ResponseEntity.ok(syndics);
    }
    
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SyndicResponseDTO>> searchSyndics(@RequestParam String name) {
        List<SyndicResponseDTO> syndics = syndicService.searchSyndicsByName(name);
        return ResponseEntity.ok(syndics);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteSyndic(@PathVariable Long id) {
        boolean deleted = syndicService.deleteSyndic(id);
        if (deleted) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Syndic supprimé avec succès");
            return ResponseEntity.ok(response);
        } else {
            Map<String, String> response = new HashMap<>();
            response.put("error", "Syndic non trouvé");
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SyndicResponseDTO> getSyndicById(@PathVariable Long id) {
        return syndicService.getSyndicById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/{id}/details")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SyndicDetailDTO> getSyndicDetailById(@PathVariable Long id) {
        return syndicService.getSyndicDetailById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
