package com.blackwindow.syndic.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.blackwindow.syndic.entities.Vote;

@Repository
public interface VoteRepository extends JpaRepository<Vote, Long> {

    @Query("SELECT v FROM Vote v JOIN v.resolution r WHERE r.reunion.idReunion = :idReunion")
    List<Vote> findByReunionId(Long idReunion);

    List<Vote> findByIdResolution(Long idResolution);

    Optional<Vote> findByIdResidentAndIdResolution(Long idResident, Long idResolution);

    @Query("SELECT v FROM Vote v JOIN FETCH v.resolution WHERE v.idResident = :residentId")
    List<Vote> findByIdResident(Long residentId);
    
    @Modifying
    void deleteByIdResident(Long residentId);
}