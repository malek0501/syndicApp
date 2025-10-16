package com.blackwindow.syndic.repositories;

import com.blackwindow.syndic.entities.Resolution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ResolutionRepository extends JpaRepository<Resolution, Long> {
    // Paginated query for resolutions by reunion IDs
    @Query("SELECT r FROM Resolution r WHERE r.reunion.idReunion IN :reunionIds")
    Page<Resolution> findByReunionIdIn(@Param("reunionIds") List<Long> reunionIds, Pageable pageable);

}