// src/main/java/com/blackwindow/syndic/repositories/ReunionRepository.java
package com.blackwindow.syndic.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.blackwindow.syndic.entities.Reunion;

public interface ReunionRepository extends JpaRepository<Reunion, Long> {
    List<Reunion> findByDateAfter(LocalDate date); // For upcoming meetings
    
    // Optimized queries with fetch joins to avoid LazyInitializationException
    @Query("SELECT DISTINCT r FROM Reunion r " +
           "LEFT JOIN FETCH r.participants p " +
           "LEFT JOIN FETCH r.documents d " +
           "LEFT JOIN FETCH r.agendaItems a " +
           "LEFT JOIN FETCH r.resolutions res " +
           "ORDER BY r.date DESC")
    List<Reunion> findAllWithAssociations();
    
    @Query("SELECT DISTINCT r FROM Reunion r " +
           "LEFT JOIN FETCH r.participants p " +
           "LEFT JOIN FETCH r.documents d " +
           "LEFT JOIN FETCH r.agendaItems a " +
           "LEFT JOIN FETCH r.resolutions res " +
           "WHERE r.idReunion = :idReunion")
    Optional<Reunion> findByIdWithAssociations(@Param("idReunion") Long idReunion);
    
    @Query("SELECT DISTINCT r FROM Reunion r " +
           "LEFT JOIN FETCH r.participants p " +
           "LEFT JOIN FETCH r.documents d " +
           "LEFT JOIN FETCH r.agendaItems a " +
           "LEFT JOIN FETCH r.resolutions res " +
           "WHERE r.date > :date " +
           "ORDER BY r.date ASC")
    List<Reunion> findUpcomingWithAssociations(@Param("date") LocalDate date);
    
    @Query("SELECT DISTINCT r FROM Reunion r " +
           "LEFT JOIN FETCH r.participants p " +
           "LEFT JOIN FETCH r.documents d " +
           "LEFT JOIN FETCH r.agendaItems a " +
           "LEFT JOIN FETCH r.resolutions res " +
           "LEFT JOIN FETCH r.residence res_entity " +
           "WHERE res_entity.syndic.id = :syndicId " +
           "ORDER BY r.date DESC")
    List<Reunion> findBySyndicIdWithAssociations(@Param("syndicId") Long syndicId);
}