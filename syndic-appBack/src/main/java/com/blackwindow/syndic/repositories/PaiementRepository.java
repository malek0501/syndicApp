package com.blackwindow.syndic.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import com.blackwindow.syndic.entities.Paiement;

@Repository
public interface PaiementRepository extends JpaRepository<Paiement, Long> {
    List<Paiement> findByResidentId(Long residentId);
    
    @Modifying
    void deleteByResidentId(Long residentId);
}