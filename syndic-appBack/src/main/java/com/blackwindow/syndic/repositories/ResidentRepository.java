package com.blackwindow.syndic.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.blackwindow.syndic.entities.Resident;

@Repository
public interface ResidentRepository extends JpaRepository<Resident, Long> {
    Optional<Resident> findByEmail(String email);

    @Query("SELECT r FROM Resident r WHERE r.residence.idResidence = :residenceId")
    List<Resident> findByResidenceId(Long residenceId);

    @Query("SELECT r FROM Resident r WHERE r.approved = false AND r.residence.syndic.id = :syndicId")
    List<Resident> findUnapprovedResidentsBySyndicId(Long syndicId);
}