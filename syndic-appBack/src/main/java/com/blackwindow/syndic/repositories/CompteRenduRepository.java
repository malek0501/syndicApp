package com.blackwindow.syndic.repositories;

import com.blackwindow.syndic.entities.CompteRendu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface CompteRenduRepository extends JpaRepository<CompteRendu, Long> {
    @Query("SELECT cr FROM CompteRendu cr WHERE cr.reunion.idReunion = :idReunion ORDER BY cr.dateCreated DESC")
    Optional<CompteRendu> findTopByReunionIdOrderByDateCreatedDesc(Long idReunion);
}