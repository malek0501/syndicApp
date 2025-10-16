package com.blackwindow.syndic.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.blackwindow.syndic.entities.Syndic;

@Repository
public interface SyndicRepository extends JpaRepository<Syndic, Long> {
    Optional<Syndic> findByEmail(String email);
    
    List<Syndic> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(String nom, String prenom);
    
    Page<Syndic> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(String nom, String prenom, Pageable pageable);
}
