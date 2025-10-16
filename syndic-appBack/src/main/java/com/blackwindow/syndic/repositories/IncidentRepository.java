package com.blackwindow.syndic.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.blackwindow.syndic.entities.EtatIncident;
import com.blackwindow.syndic.entities.Incident;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, Long> {
    
    // Find incidents by resident ID
    List<Incident> findByResidentId(Long residentId);
    
    // Find incidents by residence (for syndic dashboard)
    @Query("SELECT i FROM Incident i JOIN i.resident r WHERE r.residence.idResidence = :residenceId ORDER BY i.dateSignalement DESC")
    List<Incident> findByResidenceId(@Param("residenceId") Long residenceId);
    
    // Find incidents by syndic (all residences managed by syndic)
    @Query("SELECT i FROM Incident i JOIN i.resident r JOIN r.residence res WHERE res.syndic.id = :syndicId ORDER BY i.dateSignalement DESC")
    List<Incident> findBySyndicId(@Param("syndicId") Long syndicId);
    
    // Find incidents by status
    List<Incident> findByEtat(EtatIncident etat);
    
    // Find incidents by resident and status
    List<Incident> findByResidentIdAndEtat(Long residentId, EtatIncident etat);
    
    // Count incidents by status for a syndic
    @Query("SELECT COUNT(i) FROM Incident i JOIN i.resident r JOIN r.residence res WHERE res.syndic.id = :syndicId AND i.etat = :etat")
    Long countBySyndicIdAndEtat(@Param("syndicId") Long syndicId, @Param("etat") EtatIncident etat);
    
    @Modifying
    void deleteByResidentId(Long residentId);
}