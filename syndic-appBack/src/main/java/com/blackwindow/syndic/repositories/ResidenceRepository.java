package com.blackwindow.syndic.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.blackwindow.syndic.entities.Residence;

public interface ResidenceRepository extends JpaRepository<Residence, Long> {
    Optional<Residence> findByNom(String nom);
    
    @Query("SELECT r FROM Residence r WHERE r.syndic.id = :syndicId")
    List<Residence> findBySyndicId(Long syndicId);
}