package com.blackwindow.syndic.controllers;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.blackwindow.syndic.repositories.ResidenceRepository;
import com.blackwindow.syndic.repositories.ResidentRepository;
import com.blackwindow.syndic.repositories.SyndicRepository;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    
    private final SyndicRepository syndicRepository;
    private final ResidenceRepository residenceRepository;
    private final ResidentRepository residentRepository;

    public AdminController(SyndicRepository syndicRepository, 
                          ResidenceRepository residenceRepository,
                          ResidentRepository residentRepository) {
        this.syndicRepository = syndicRepository;
        this.residenceRepository = residenceRepository;
        this.residentRepository = residentRepository;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getAdminStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("totalSyndics", syndicRepository.count());
        stats.put("totalResidences", residenceRepository.count());
        stats.put("totalResidents", residentRepository.count());
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/syndics/count")
    public ResponseEntity<Map<String, Long>> getSyndicCount() {
        long count = syndicRepository.count();
        Map<String, Long> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/residences/count")
    public ResponseEntity<Map<String, Long>> getResidenceCount() {
        long count = residenceRepository.count();
        Map<String, Long> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/residents/count")
    public ResponseEntity<Map<String, Long>> getResidentCount() {
        long count = residentRepository.count();
        Map<String, Long> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
    }
}