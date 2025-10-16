package com.blackwindow.syndic.controllers;

import com.blackwindow.syndic.dto.ResidenceRequestDTO;
import com.blackwindow.syndic.entities.Residence;
import com.blackwindow.syndic.entities.Resident;
import com.blackwindow.syndic.services.ResidenceService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/residences")
public class ResidenceController {

    private final ResidenceService residenceService;

    public ResidenceController(ResidenceService residenceService) {
        this.residenceService = residenceService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createResidence(@Valid @RequestBody ResidenceRequestDTO residenceDTO) {
        Residence residence = residenceService.createResidenceWithSyndic(residenceDTO);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "✅ Residence created successfully");
        response.put("id", residence.getIdResidence());
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<Residence>> getAllResidences() {
        List<Residence> residences = residenceService.findAllResidences();
        return ResponseEntity.ok(residences);
    }

    @GetMapping("/syndic/{syndicId}")
    public ResponseEntity<List<Residence>> getResidencesBySyndic(@PathVariable Long syndicId) {
        List<Residence> residences = residenceService.findResidencesBySyndicId(syndicId);
        return ResponseEntity.ok(residences);
    }

    @GetMapping("/{id}/residents")
    public ResponseEntity<List<Resident>> getResidentsByResidence(@PathVariable Long id) {
        List<Resident> residents = residenceService.findResidentsByResidenceId(id);
        return ResponseEntity.ok(residents);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Residence> getResidenceById(@PathVariable Long id) {
        Residence residence = residenceService.getResidenceById(id);
        return ResponseEntity.ok(residence);
    }
}
